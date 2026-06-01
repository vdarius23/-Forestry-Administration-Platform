package com.forestapp.finalapp.service;

import com.forestapp.finalapp.dto.ApiMessageResponse;
import com.forestapp.finalapp.dto.AuthSessionResponse;
import com.forestapp.finalapp.dto.LoginChallengeResponse;
import com.forestapp.finalapp.dto.LoginVerifyRequest;
import com.forestapp.finalapp.dto.PasswordRecoveryChallengeResponse;
import com.forestapp.finalapp.dto.PasswordRecoveryRequest;
import com.forestapp.finalapp.dto.PasswordResetRequest;
import com.forestapp.finalapp.dto.RegisterRequest;
import com.forestapp.finalapp.dto.RegisterResponse;
import com.forestapp.entity.AccessRole;
import com.forestapp.entity.User;
import com.forestapp.enums.AccessRoleCode;
import com.forestapp.enums.UserRole;
import com.forestapp.exception.BadRequestException;
import com.forestapp.exception.ForbiddenOperationException;
import com.forestapp.exception.NotFoundException;
import com.forestapp.repository.AccessRoleRepository;
import com.forestapp.repository.UserRepository;
import com.forestapp.security.AppUserPrincipal;
import com.forestapp.dto.LoginRequest;
import java.security.SecureRandom;
import java.time.Clock;
import java.time.Instant;
import java.util.Arrays;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;
import java.util.stream.Collectors;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Profile;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

@Service
@Profile("final")
public class FinalSecureAuthService {

    private static final SecureRandom RANDOM = new SecureRandom();
    private static final List<String> REQUIRED_FACTORS =
            Arrays.asList("PASSWORD", "ONE_TIME_CODE", "SECURITY_PHRASE");

    private final AuthenticationManager authenticationManager;
    private final UserRepository userRepository;
    private final AccessRoleRepository accessRoleRepository;
    private final PasswordEncoder passwordEncoder;
    private final FinalSecureSessionService sessionService;
    private final Clock clock = Clock.systemUTC();
    private final Map<String, LoginChallengeState> loginChallenges =
            new ConcurrentHashMap<String, LoginChallengeState>();
    private final Map<String, PasswordRecoveryState> recoveryChallenges =
            new ConcurrentHashMap<String, PasswordRecoveryState>();

    @Value("${app.auth.expose-demo-codes:true}")
    private boolean exposeDemoCodes;

    @Value("${app.auth.challenge-timeout-ms:300000}")
    private long challengeTimeoutMs;

    @Value("${app.auth.recovery-timeout-ms:600000}")
    private long recoveryTimeoutMs;

    @Value("${app.auth.invite-code.contractor:FOREST-CONTRACTOR-2026}")
    private String contractorInviteCode;

    @Value("${app.auth.invite-code.ocol:FOREST-OCOL-2026}")
    private String ocolInviteCode;

    @Value("${app.auth.invite-code.authority:FOREST-AUTHORITY-2026}")
    private String authorityInviteCode;

    public FinalSecureAuthService(AuthenticationManager authenticationManager,
                                  UserRepository userRepository,
                                  AccessRoleRepository accessRoleRepository,
                                  PasswordEncoder passwordEncoder,
                                  FinalSecureSessionService sessionService) {
        this.authenticationManager = authenticationManager;
        this.userRepository = userRepository;
        this.accessRoleRepository = accessRoleRepository;
        this.passwordEncoder = passwordEncoder;
        this.sessionService = sessionService;
    }

    public LoginChallengeResponse startLogin(LoginRequest request) {
        cleanupExpiredState();

        String email = normalizeEmail(request.getEmail());
        try {
            authenticationManager.authenticate(
                    new UsernamePasswordAuthenticationToken(email, request.getPassword()));
        } catch (BadCredentialsException ex) {
            throw new BadCredentialsException("Login failed. Please verify your email and password.");
        }

        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new BadCredentialsException("Login failed. Please verify your email and password."));
        ensureSecurityPhraseConfigured(user);

        Instant now = clock.instant();
        LoginChallengeState challenge = new LoginChallengeState(
                UUID.randomUUID().toString(),
                user.getId(),
                generateNumericCode(),
                now.plusMillis(challengeTimeoutMs));
        loginChallenges.put(challenge.getChallengeId(), challenge);

        return LoginChallengeResponse.builder()
                .challengeId(challenge.getChallengeId())
                .expiresAt(challenge.getExpiresAt().toString())
                .deliveryHint(maskEmail(user.getEmail()))
                .securityPrompt("Enter the personal security phrase saved during registration.")
                .requiredFactors(REQUIRED_FACTORS)
                .demoOneTimeCode(exposeDemoCodes ? challenge.getOneTimeCode() : null)
                .build();
    }

    public AuthSessionResponse verifyLogin(LoginVerifyRequest request) {
        cleanupExpiredState();

        LoginChallengeState challenge = loginChallenges.get(request.getChallengeId().trim());
        if (challenge == null || challenge.getExpiresAt().isBefore(clock.instant())) {
            loginChallenges.remove(request.getChallengeId());
            throw new BadCredentialsException("The sign-in verification step has expired. Start again.");
        }

        User user = userRepository.findById(challenge.getUserId())
                .orElseThrow(() -> new NotFoundException("The user linked to this challenge no longer exists."));
        ensureSecurityPhraseConfigured(user);

        if (!challenge.getOneTimeCode().equals(request.getOneTimeCode().trim())) {
            throw new BadCredentialsException("The verification code is invalid.");
        }

        if (!passwordEncoder.matches(
                normalizeSecurityPhrase(request.getSecurityPhrase()),
                user.getSecurityPhraseHash())) {
            throw new BadCredentialsException("The security phrase is invalid.");
        }

        loginChallenges.remove(challenge.getChallengeId());
        return sessionService.createSession(user);
    }

    public RegisterResponse register(RegisterRequest request) {
        cleanupExpiredState();

        String email = normalizeEmail(request.getEmail());
        if (userRepository.existsByEmail(email)) {
            throw new BadRequestException("A user with this email already exists.");
        }

        validateInviteCode(request.getRole(), request.getInviteCode());
        validatePasswordStrength(request.getPassword());

        Set<AccessRole> accessRoles = resolveAccessRoles(request.getRole());
        User user = userRepository.save(User.builder()
                .name(request.getName().trim())
                .email(email)
                .password(passwordEncoder.encode(request.getPassword()))
                .securityPhraseHash(passwordEncoder.encode(normalizeSecurityPhrase(request.getSecurityPhrase())))
                .role(request.getRole())
                .accessRoles(accessRoles)
                .build());

        AppUserPrincipal principal = new AppUserPrincipal(user);
        return RegisterResponse.builder()
                .userId(user.getId())
                .name(user.getName())
                .email(user.getEmail())
                .role(user.getRole())
                .accessRoles(principal.getAccessRoles().stream().map(Enum::name).collect(Collectors.toList()))
                .permissions(principal.getPermissions().stream().map(Enum::name).collect(Collectors.toList()))
                .message("Registration completed. Finish the 3-step sign-in flow to open a secure session.")
                .build();
    }

    public PasswordRecoveryChallengeResponse beginPasswordRecovery(PasswordRecoveryRequest request) {
        cleanupExpiredState();

        User user = userRepository.findByEmail(normalizeEmail(request.getEmail()))
                .orElseThrow(() -> new NotFoundException("No user is registered with this email address."));
        ensureSecurityPhraseConfigured(user);

        Instant now = clock.instant();
        PasswordRecoveryState challenge = new PasswordRecoveryState(
                UUID.randomUUID().toString(),
                user.getId(),
                generateNumericCode(),
                now.plusMillis(recoveryTimeoutMs));
        recoveryChallenges.put(challenge.getRecoveryId(), challenge);

        return PasswordRecoveryChallengeResponse.builder()
                .recoveryId(challenge.getRecoveryId())
                .expiresAt(challenge.getExpiresAt().toString())
                .deliveryHint(maskEmail(user.getEmail()))
                .demoRecoveryCode(exposeDemoCodes ? challenge.getRecoveryCode() : null)
                .build();
    }

    public ApiMessageResponse resetPassword(PasswordResetRequest request) {
        cleanupExpiredState();

        PasswordRecoveryState challenge = recoveryChallenges.get(request.getRecoveryId().trim());
        if (challenge == null || challenge.getExpiresAt().isBefore(clock.instant())) {
            recoveryChallenges.remove(request.getRecoveryId());
            throw new BadCredentialsException("The password recovery request has expired. Start again.");
        }

        User user = userRepository.findById(challenge.getUserId())
                .orElseThrow(() -> new NotFoundException("The user linked to this recovery request is missing."));
        ensureSecurityPhraseConfigured(user);

        if (!challenge.getRecoveryCode().equals(request.getRecoveryCode().trim())) {
            throw new BadCredentialsException("The recovery code is invalid.");
        }

        if (!passwordEncoder.matches(
                normalizeSecurityPhrase(request.getSecurityPhrase()),
                user.getSecurityPhraseHash())) {
            throw new BadCredentialsException("The security phrase is invalid.");
        }

        validatePasswordStrength(request.getNewPassword());

        user.setPassword(passwordEncoder.encode(request.getNewPassword()));
        userRepository.save(user);
        sessionService.revokeUserSessions(user.getId());
        recoveryChallenges.remove(challenge.getRecoveryId());

        return new ApiMessageResponse("Password updated. Sign in again with the new credentials.");
    }

    public AuthSessionResponse currentSession(AppUserPrincipal principal, String token) {
        return sessionService.currentSession(principal, token);
    }

    public ApiMessageResponse logout(String token) {
        sessionService.logout(token);
        return new ApiMessageResponse("Secure session closed.");
    }

    private Set<AccessRole> resolveAccessRoles(UserRole role) {
        AccessRoleCode accessRoleCode = role == UserRole.AUTHORITY
                ? AccessRoleCode.ADMIN
                : AccessRoleCode.USER;
        AccessRole accessRole = accessRoleRepository.findByCode(accessRoleCode)
                .orElseThrow(() -> new IllegalStateException("Access role " + accessRoleCode + " is not configured."));
        return new LinkedHashSet<AccessRole>(Arrays.asList(accessRole));
    }

    private void ensureSecurityPhraseConfigured(User user) {
        if (user.getSecurityPhraseHash() == null || user.getSecurityPhraseHash().trim().isEmpty()) {
            throw new BadRequestException(
                    "This account is missing a security phrase. Update it from the admin workspace before signing in.");
        }
    }

    private void cleanupExpiredState() {
        Instant now = clock.instant();
        loginChallenges.entrySet().removeIf((entry) -> entry.getValue().getExpiresAt().isBefore(now));
        recoveryChallenges.entrySet().removeIf((entry) -> entry.getValue().getExpiresAt().isBefore(now));
    }

    private void validateInviteCode(UserRole role, String inviteCode) {
        String expected;
        if (role == UserRole.CONTRACTOR) {
            expected = contractorInviteCode;
        } else if (role == UserRole.OCOL) {
            expected = ocolInviteCode;
        } else {
            expected = authorityInviteCode;
        }

        if (!expected.equals(inviteCode.trim())) {
            throw new ForbiddenOperationException("The invite code does not match the selected role.");
        }
    }

    private void validatePasswordStrength(String password) {
        boolean longEnough = password != null && password.length() >= 10;
        boolean hasUpper = password != null && password.matches(".*[A-Z].*");
        boolean hasLower = password != null && password.matches(".*[a-z].*");
        boolean hasDigit = password != null && password.matches(".*\\d.*");
        boolean hasSpecial = password != null && password.matches(".*[^A-Za-z0-9].*");
        if (!(longEnough && hasUpper && hasLower && hasDigit && hasSpecial)) {
            throw new BadRequestException(
                    "Passwords must be at least 10 characters long and include upper, lower, digit, and special characters.");
        }
    }

    private String normalizeEmail(String email) {
        return email == null ? "" : email.trim().toLowerCase(Locale.ROOT);
    }

    private String normalizeSecurityPhrase(String phrase) {
        return phrase == null ? "" : phrase.trim().toLowerCase(Locale.ROOT);
    }

    private String maskEmail(String email) {
        int at = email.indexOf('@');
        if (at <= 1) {
            return email;
        }

        String local = email.substring(0, at);
        String domain = email.substring(at);
        return local.charAt(0)
                + repeat('*', Math.max(1, local.length() - 2))
                + local.charAt(local.length() - 1)
                + domain;
    }

    private String repeat(char character, int times) {
        StringBuilder builder = new StringBuilder();
        for (int index = 0; index < times; index += 1) {
            builder.append(character);
        }
        return builder.toString();
    }

    private String generateNumericCode() {
        int value = 100000 + RANDOM.nextInt(900000);
        return String.valueOf(value);
    }

    private static final class LoginChallengeState {
        private final String challengeId;
        private final Long userId;
        private final String oneTimeCode;
        private final Instant expiresAt;

        private LoginChallengeState(String challengeId,
                                    Long userId,
                                    String oneTimeCode,
                                    Instant expiresAt) {
            this.challengeId = challengeId;
            this.userId = userId;
            this.oneTimeCode = oneTimeCode;
            this.expiresAt = expiresAt;
        }

        private String getChallengeId() {
            return challengeId;
        }

        private Long getUserId() {
            return userId;
        }

        private String getOneTimeCode() {
            return oneTimeCode;
        }

        private Instant getExpiresAt() {
            return expiresAt;
        }
    }

    private static final class PasswordRecoveryState {
        private final String recoveryId;
        private final Long userId;
        private final String recoveryCode;
        private final Instant expiresAt;

        private PasswordRecoveryState(String recoveryId,
                                      Long userId,
                                      String recoveryCode,
                                      Instant expiresAt) {
            this.recoveryId = recoveryId;
            this.userId = userId;
            this.recoveryCode = recoveryCode;
            this.expiresAt = expiresAt;
        }

        private String getRecoveryId() {
            return recoveryId;
        }

        private Long getUserId() {
            return userId;
        }

        private String getRecoveryCode() {
            return recoveryCode;
        }

        private Instant getExpiresAt() {
            return expiresAt;
        }
    }
}
