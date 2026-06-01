package com.forestapp.finalapp.service;

import com.forestapp.finalapp.dto.AuthSessionResponse;
import com.forestapp.entity.User;
import com.forestapp.exception.UnauthorizedOperationException;
import com.forestapp.security.AppUserPrincipal;
import com.forestapp.service.JwtService;
import java.time.Clock;
import java.time.Instant;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;
import java.util.stream.Collectors;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Service;

@Service
@Profile("final")
public class FinalSecureSessionService {

    private final Map<String, SessionRecord> sessions = new ConcurrentHashMap<String, SessionRecord>();
    private final JwtService jwtService;
    private final Clock clock = Clock.systemUTC();

    @Value("${app.auth.idle-timeout-ms:300000}")
    private long idleTimeoutMs;

    @Value("${app.jwt.expiration-ms}")
    private long jwtExpirationMs;

    public FinalSecureSessionService(JwtService jwtService) {
        this.jwtService = jwtService;
    }

    public AuthSessionResponse createSession(User user) {
        cleanupExpiredSessions();
        revokeUserSessions(user.getId());

        AppUserPrincipal principal = new AppUserPrincipal(user);
        Instant now = clock.instant();
        String sessionId = UUID.randomUUID().toString();
        List<String> accessRoles = principal.getAccessRoles().stream()
                .map(Enum::name)
                .collect(Collectors.toList());
        List<String> permissions = principal.getPermissions().stream()
                .map(Enum::name)
                .collect(Collectors.toList());
        String token = jwtService.generateToken(
                principal,
                Collections.<String, Object>singletonMap("sid", sessionId));

        SessionRecord record = new SessionRecord(
                sessionId,
                user.getId(),
                user.getName(),
                user.getEmail(),
                user.getRole().name(),
                accessRoles,
                permissions,
                token,
                now,
                now.plusMillis(jwtExpirationMs),
                now);
        sessions.put(sessionId, record);
        return toResponse(record);
    }

    public AuthSessionResponse currentSession(AppUserPrincipal principal, String token) {
        cleanupExpiredSessions();
        SessionRecord record = requireActiveSession(extractSessionId(token), principal.getUsername());
        return toResponse(record);
    }

    public void validateSessionToken(String token, AppUserPrincipal principal) {
        cleanupExpiredSessions();
        requireActiveSession(extractSessionId(token), principal.getUsername());
    }

    public void logout(String token) {
        String sessionId = extractSessionId(token);
        if (sessionId != null) {
            sessions.remove(sessionId);
        }
    }

    public void revokeUserSessions(Long userId) {
        sessions.entrySet().removeIf((entry) -> entry.getValue().getUserId().equals(userId));
    }

    private SessionRecord requireActiveSession(String sessionId, String email) {
        if (sessionId == null || sessionId.trim().isEmpty()) {
            throw new UnauthorizedOperationException("The active session is no longer valid.");
        }

        SessionRecord record = sessions.get(sessionId);
        if (record == null || !record.getEmail().equalsIgnoreCase(email)) {
            throw new UnauthorizedOperationException("The active session is no longer valid.");
        }

        Instant now = clock.instant();
        if (record.getExpiresAt().isBefore(now)) {
            sessions.remove(sessionId);
            throw new UnauthorizedOperationException("Your secure session expired. Please sign in again.");
        }

        if (record.getLastActivityAt().plusMillis(idleTimeoutMs).isBefore(now)) {
            sessions.remove(sessionId);
            throw new UnauthorizedOperationException("Your secure session expired because of inactivity.");
        }

        record.setLastActivityAt(now);
        return record;
    }

    private void cleanupExpiredSessions() {
        Instant now = clock.instant();
        sessions.entrySet().removeIf((entry) -> entry.getValue().getExpiresAt().isBefore(now));
    }

    private String extractSessionId(String token) {
        try {
            return jwtService.extractAllClaims(token).get("sid", String.class);
        } catch (RuntimeException ex) {
            return null;
        }
    }

    private AuthSessionResponse toResponse(SessionRecord record) {
        return AuthSessionResponse.builder()
                .userId(record.getUserId())
                .name(record.getName())
                .email(record.getEmail())
                .role(com.forestapp.enums.UserRole.valueOf(record.getRole()))
                .accessRoles(record.getAccessRoles())
                .permissions(record.getPermissions())
                .token(record.getToken())
                .sessionId(record.getSessionId())
                .issuedAt(record.getIssuedAt().toString())
                .expiresAt(record.getExpiresAt().toString())
                .lastActivityAt(record.getLastActivityAt().toString())
                .idleTimeoutMs(idleTimeoutMs)
                .build();
    }

    private static final class SessionRecord {
        private final String sessionId;
        private final Long userId;
        private final String name;
        private final String email;
        private final String role;
        private final List<String> accessRoles;
        private final List<String> permissions;
        private final String token;
        private final Instant issuedAt;
        private final Instant expiresAt;
        private volatile Instant lastActivityAt;

        private SessionRecord(String sessionId,
                              Long userId,
                              String name,
                              String email,
                              String role,
                              List<String> accessRoles,
                              List<String> permissions,
                              String token,
                              Instant issuedAt,
                              Instant expiresAt,
                              Instant lastActivityAt) {
            this.sessionId = sessionId;
            this.userId = userId;
            this.name = name;
            this.email = email;
            this.role = role;
            this.accessRoles = accessRoles;
            this.permissions = permissions;
            this.token = token;
            this.issuedAt = issuedAt;
            this.expiresAt = expiresAt;
            this.lastActivityAt = lastActivityAt;
        }

        private String getSessionId() {
            return sessionId;
        }

        private Long getUserId() {
            return userId;
        }

        private String getName() {
            return name;
        }

        private String getEmail() {
            return email;
        }

        private String getRole() {
            return role;
        }

        private List<String> getAccessRoles() {
            return accessRoles;
        }

        private List<String> getPermissions() {
            return permissions;
        }

        private String getToken() {
            return token;
        }

        private Instant getIssuedAt() {
            return issuedAt;
        }

        private Instant getExpiresAt() {
            return expiresAt;
        }

        private Instant getLastActivityAt() {
            return lastActivityAt;
        }

        private void setLastActivityAt(Instant lastActivityAt) {
            this.lastActivityAt = lastActivityAt;
        }
    }
}
