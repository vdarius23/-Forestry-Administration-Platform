package com.forestapp.assignment2.service;

import com.forestapp.assignment2.domain.UserRole;
import com.forestapp.assignment2.dto.ApiMessageResponse;
import com.forestapp.assignment2.dto.AuthSessionResponse;
import com.forestapp.assignment2.dto.LoginChallengeResponse;
import com.forestapp.assignment2.dto.LoginRequest;
import com.forestapp.assignment2.dto.LoginVerifyRequest;
import com.forestapp.assignment2.dto.PasswordRecoveryChallengeResponse;
import com.forestapp.assignment2.dto.PasswordRecoveryRequest;
import com.forestapp.assignment2.dto.PasswordResetRequest;
import com.forestapp.assignment2.dto.RegisterRequest;
import com.forestapp.assignment2.dto.RegisterResponse;
import com.forestapp.assignment2.exception.ApiException;
import com.forestapp.assignment2.model.AuthSession;
import com.forestapp.assignment2.model.DemoUser;
import com.forestapp.assignment2.model.LoginChallenge;
import com.forestapp.assignment2.model.PasswordRecoveryChallenge;
import io.jsonwebtoken.Claims;
import io.jsonwebtoken.JwtException;
import java.security.SecureRandom;
import java.time.Clock;
import java.time.Instant;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;
import javax.servlet.http.HttpServletRequest;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

@Service
public class DemoAuthService {

  private static final SecureRandom RANDOM = new SecureRandom();
  private static final List<String> REQUIRED_FACTORS =
      Arrays.asList("PASSWORD", "ONE_TIME_CODE", "SECURITY_PHRASE");

  private final Assignment2Store store;
  private final PasswordEncoder passwordEncoder;
  private final AssignmentJwtService jwtService;
  private final Clock clock;
  private final Map<String, AuthSession> sessions = new ConcurrentHashMap<String, AuthSession>();
  private final Map<String, LoginChallenge> loginChallenges =
      new ConcurrentHashMap<String, LoginChallenge>();
  private final Map<String, PasswordRecoveryChallenge> recoveryChallenges =
      new ConcurrentHashMap<String, PasswordRecoveryChallenge>();

  @Value("${app.auth.expose-demo-codes:true}")
  private boolean exposeDemoCodes;

  @Value("${app.auth.idle-timeout-ms:300000}")
  private long idleTimeoutMs;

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

  public DemoAuthService(
      Assignment2Store store,
      PasswordEncoder passwordEncoder,
      AssignmentJwtService jwtService,
      Clock clock) {
    this.store = store;
    this.passwordEncoder = passwordEncoder;
    this.jwtService = jwtService;
    this.clock = clock;
  }

  public LoginChallengeResponse login(LoginRequest request) {
    cleanupExpiredState();

    DemoUser user =
        store.findUserByEmail(normalizeEmail(request.getEmail()))
            .orElseThrow(
                () ->
                    new ApiException(
                        HttpStatus.UNAUTHORIZED,
                        "Login failed. Please verify your email and password."));

    if (!passwordEncoder.matches(request.getPassword(), user.getPasswordHash())) {
      throw new ApiException(
          HttpStatus.UNAUTHORIZED, "Login failed. Please verify your email and password.");
    }

    Instant now = clock.instant();
    LoginChallenge challenge =
        LoginChallenge.builder()
            .challengeId(UUID.randomUUID().toString())
            .userId(user.getId())
            .oneTimeCode(generateNumericCode())
            .createdAt(now)
            .expiresAt(now.plusMillis(challengeTimeoutMs))
            .build();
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

    LoginChallenge challenge =
        loginChallenges.get(request.getChallengeId().trim());
    if (challenge == null || challenge.getExpiresAt().isBefore(clock.instant())) {
      loginChallenges.remove(request.getChallengeId());
      throw new ApiException(
          HttpStatus.UNAUTHORIZED, "The sign-in verification step has expired. Start again.");
    }

    DemoUser user =
        store.findUserById(challenge.getUserId())
            .orElseThrow(
                () ->
                    new ApiException(
                        HttpStatus.UNAUTHORIZED, "The user linked to this challenge no longer exists."));

    if (!challenge.getOneTimeCode().equals(request.getOneTimeCode().trim())) {
      throw new ApiException(HttpStatus.UNAUTHORIZED, "The verification code is invalid.");
    }

    if (!normalizeSecurityPhrase(user.getSecurityPhrase())
        .equals(normalizeSecurityPhrase(request.getSecurityPhrase()))) {
      throw new ApiException(HttpStatus.UNAUTHORIZED, "The security phrase is invalid.");
    }

    loginChallenges.remove(challenge.getChallengeId());
    revokeUserSessions(user.getId());

    AuthSession session = createSession(user);
    List<String> permissions = permissionsFor(user.getRole());
    String token = jwtService.generateToken(user, session, permissions);
    sessions.put(session.getSessionId(), session);
    return toAuthSessionResponse(user, session, permissions, token);
  }

  public RegisterResponse register(RegisterRequest request) {
    cleanupExpiredState();

    String email = normalizeEmail(request.getEmail());
    if (store.findUserByEmail(email).isPresent()) {
      throw new ApiException(HttpStatus.CONFLICT, "A user with this email already exists.");
    }

    validateInviteCode(request.getRole(), request.getInviteCode());
    validatePasswordStrength(request.getPassword());

    DemoUser user =
        DemoUser.builder()
            .id(store.nextUserId())
            .name(request.getName().trim())
            .email(email)
            .passwordHash(passwordEncoder.encode(request.getPassword()))
            .securityPhrase(normalizeSecurityPhrase(request.getSecurityPhrase()))
            .role(request.getRole())
            .build();
    store.saveUser(user);

    return RegisterResponse.builder()
        .userId(user.getId())
        .name(user.getName())
        .email(user.getEmail())
        .role(user.getRole())
        .permissions(permissionsFor(user.getRole()))
        .message(
            "Registration completed. Finish the 3-step sign-in flow to open a secure session.")
        .build();
  }

  public PasswordRecoveryChallengeResponse requestPasswordRecovery(
      PasswordRecoveryRequest request) {
    cleanupExpiredState();

    DemoUser user =
        store.findUserByEmail(normalizeEmail(request.getEmail()))
            .orElseThrow(
                () ->
                    new ApiException(
                        HttpStatus.NOT_FOUND,
                        "No user is registered with this email address."));

    Instant now = clock.instant();
    PasswordRecoveryChallenge challenge =
        PasswordRecoveryChallenge.builder()
            .recoveryId(UUID.randomUUID().toString())
            .userId(user.getId())
            .recoveryCode(generateNumericCode())
            .createdAt(now)
            .expiresAt(now.plusMillis(recoveryTimeoutMs))
            .build();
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

    PasswordRecoveryChallenge challenge =
        recoveryChallenges.get(request.getRecoveryId().trim());
    if (challenge == null || challenge.getExpiresAt().isBefore(clock.instant())) {
      recoveryChallenges.remove(request.getRecoveryId());
      throw new ApiException(
          HttpStatus.UNAUTHORIZED, "The password recovery request has expired. Start again.");
    }

    DemoUser user =
        store.findUserById(challenge.getUserId())
            .orElseThrow(
                () ->
                    new ApiException(
                        HttpStatus.NOT_FOUND, "The user linked to this recovery request is missing."));

    if (!challenge.getRecoveryCode().equals(request.getRecoveryCode().trim())) {
      throw new ApiException(HttpStatus.UNAUTHORIZED, "The recovery code is invalid.");
    }

    if (!normalizeSecurityPhrase(user.getSecurityPhrase())
        .equals(normalizeSecurityPhrase(request.getSecurityPhrase()))) {
      throw new ApiException(HttpStatus.UNAUTHORIZED, "The security phrase is invalid.");
    }

    validatePasswordStrength(request.getNewPassword());

    user.setPasswordHash(passwordEncoder.encode(request.getNewPassword()));
    store.saveUser(user);
    revokeUserSessions(user.getId());
    recoveryChallenges.remove(challenge.getRecoveryId());

    return new ApiMessageResponse("Password updated. Sign in again with the new credentials.");
  }

  public AuthSessionResponse currentSession(HttpServletRequest request) {
    ResolvedSession resolved = requireSession(request, true);
    return toAuthSessionResponse(
        resolved.user, resolved.session, resolved.session.getPermissions(), resolved.token);
  }

  public ApiMessageResponse logout(HttpServletRequest request) {
    ResolvedSession resolved = requireSession(request, false);
    if (resolved != null) {
      sessions.remove(resolved.session.getSessionId());
    }
    return new ApiMessageResponse("Secure session closed.");
  }

  public DemoUser requireUser(HttpServletRequest request) {
    return requireSession(request, true).user;
  }

  public void assertRole(DemoUser user, UserRole role, String message) {
    if (user.getRole() != role) {
      throw new ApiException(HttpStatus.FORBIDDEN, message);
    }
  }

  private AuthSession createSession(DemoUser user) {
    Instant now = clock.instant();
    List<String> permissions = permissionsFor(user.getRole());
    return AuthSession.builder()
        .sessionId(UUID.randomUUID().toString())
        .userId(user.getId())
        .email(user.getEmail())
        .role(user.getRole())
        .permissions(permissions)
        .issuedAt(now)
        .expiresAt(now.plusMillis(jwtService.getTokenExpirationMs()))
        .lastActivityAt(now)
        .build();
  }

  private AuthSessionResponse toAuthSessionResponse(
      DemoUser user, AuthSession session, List<String> permissions, String token) {
    return AuthSessionResponse.builder()
        .userId(user.getId())
        .name(user.getName())
        .email(user.getEmail())
        .role(user.getRole())
        .permissions(permissions)
        .token(token)
        .sessionId(session.getSessionId())
        .issuedAt(session.getIssuedAt().toString())
        .expiresAt(session.getExpiresAt().toString())
        .lastActivityAt(session.getLastActivityAt().toString())
        .idleTimeoutMs(idleTimeoutMs)
        .build();
  }

  private ResolvedSession requireSession(HttpServletRequest request, boolean touchActivity) {
    cleanupExpiredState();
    String token = extractToken(request);
    if (token == null) {
      if (touchActivity) {
        throw new ApiException(HttpStatus.UNAUTHORIZED, "You need to sign in first.");
      }
      return null;
    }

    Claims claims;
    try {
      claims = jwtService.parseToken(token);
    } catch (JwtException ex) {
      if (touchActivity) {
        throw new ApiException(HttpStatus.UNAUTHORIZED, "The secure session token is invalid.");
      }
      return null;
    }

    String sessionId = claims.get("sid", String.class);
    Long userId = claims.get("uid", Long.class);
    AuthSession session = sessions.get(sessionId);
    if (session == null || !session.getUserId().equals(userId)) {
      throw new ApiException(HttpStatus.UNAUTHORIZED, "The active session is no longer valid.");
    }

    Instant now = clock.instant();
    if (session.getExpiresAt().isBefore(now)
        || session.getLastActivityAt().plusMillis(idleTimeoutMs).isBefore(now)) {
      sessions.remove(sessionId);
      throw new ApiException(
          HttpStatus.UNAUTHORIZED, "Your secure session expired because of inactivity.");
    }

    if (touchActivity) {
      session.setLastActivityAt(now);
      sessions.put(sessionId, session);
    }

    DemoUser user =
        store.findUserById(userId)
            .orElseThrow(
                () ->
                    new ApiException(
                        HttpStatus.UNAUTHORIZED, "The session user no longer exists."));

    return new ResolvedSession(user, session, token);
  }

  private String extractToken(HttpServletRequest request) {
    String authorization = request.getHeader(HttpHeaders.AUTHORIZATION);
    if (authorization == null || !authorization.startsWith("Bearer ")) {
      return null;
    }
    return authorization.substring("Bearer ".length()).trim();
  }

  private void cleanupExpiredState() {
    Instant now = clock.instant();
    loginChallenges.entrySet().removeIf(entry -> entry.getValue().getExpiresAt().isBefore(now));
    recoveryChallenges.entrySet().removeIf(entry -> entry.getValue().getExpiresAt().isBefore(now));
    sessions.entrySet().removeIf(entry -> entry.getValue().getExpiresAt().isBefore(now));
  }

  private void revokeUserSessions(Long userId) {
    sessions.entrySet().removeIf(entry -> entry.getValue().getUserId().equals(userId));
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
      throw new ApiException(HttpStatus.FORBIDDEN, "The invite code does not match the selected role.");
    }
  }

  private void validatePasswordStrength(String password) {
    boolean longEnough = password != null && password.length() >= 10;
    boolean hasUpper = password != null && password.matches(".*[A-Z].*");
    boolean hasLower = password != null && password.matches(".*[a-z].*");
    boolean hasDigit = password != null && password.matches(".*\\d.*");
    boolean hasSpecial = password != null && password.matches(".*[^A-Za-z0-9].*");
    if (!(longEnough && hasUpper && hasLower && hasDigit && hasSpecial)) {
      throw new ApiException(
          HttpStatus.BAD_REQUEST,
          "Passwords must be at least 10 characters long and include upper, lower, digit, and special characters.");
    }
  }

  private List<String> permissionsFor(UserRole role) {
    List<String> permissions = new ArrayList<String>();
    if (role == UserRole.CONTRACTOR) {
      permissions.add("FOREST_READ_OWN");
      permissions.add("REQUEST_CREATE_OWN");
      permissions.add("REQUEST_EDIT_OWN");
      permissions.add("REQUEST_DELETE_OWN");
      permissions.add("MARKING_VIEW_OWN");
    } else if (role == UserRole.OCOL) {
      permissions.add("FOREST_READ_DISTRICT");
      permissions.add("REQUEST_REVIEW_DISTRICT");
      permissions.add("REQUEST_APPROVE_DISTRICT");
      permissions.add("MARKING_SCHEDULE");
      permissions.add("EXPLOITATION_MONITOR");
    } else {
      permissions.add("FOREST_READ_ALL");
      permissions.add("REQUEST_VIEW_ALL");
      permissions.add("ALERT_VIEW_ALL");
      permissions.add("ALERT_SETTINGS_WRITE");
      permissions.add("SIMULATION_CONTROL");
    }
    return permissions;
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

  private static final class ResolvedSession {
    private final DemoUser user;
    private final AuthSession session;
    private final String token;

    private ResolvedSession(DemoUser user, AuthSession session, String token) {
      this.user = user;
      this.session = session;
      this.token = token;
    }
  }
}
