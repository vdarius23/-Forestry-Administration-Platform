package com.forestapp.assignment2.service;

import com.forestapp.assignment2.model.AuthSession;
import com.forestapp.assignment2.model.DemoUser;
import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.io.Decoders;
import io.jsonwebtoken.security.Keys;
import java.nio.charset.StandardCharsets;
import java.security.Key;
import java.time.Clock;
import java.time.Instant;
import java.util.Date;
import java.util.List;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

@Service
public class AssignmentJwtService {

  private final Clock clock;

  @Value("${app.jwt.secret:final-demo-secret-needs-to-be-overridden-for-lab-https-token}")
  private String jwtSecret;

  @Value("${app.jwt.expiration-ms:43200000}")
  private long jwtExpirationMs;

  public AssignmentJwtService(Clock clock) {
    this.clock = clock;
  }

  public String generateToken(DemoUser user, AuthSession session, List<String> permissions) {
    Instant now = clock.instant();
    Date issuedAt = Date.from(now);
    Date expiresAt = Date.from(now.plusMillis(jwtExpirationMs));
    return Jwts.builder()
        .setSubject(user.getEmail())
        .claim("uid", user.getId())
        .claim("role", user.getRole().name())
        .claim("sid", session.getSessionId())
        .claim("permissions", permissions)
        .setIssuedAt(issuedAt)
        .setExpiration(expiresAt)
        .signWith(getSigningKey())
        .compact();
  }

  public Claims parseToken(String token) {
    return Jwts.parserBuilder()
        .setSigningKey(getSigningKey())
        .build()
        .parseClaimsJws(token)
        .getBody();
  }

  public long getTokenExpirationMs() {
    return jwtExpirationMs;
  }

  private Key getSigningKey() {
    byte[] keyBytes;
    try {
      keyBytes = Decoders.BASE64.decode(jwtSecret);
    } catch (RuntimeException ex) {
      keyBytes = jwtSecret.getBytes(StandardCharsets.UTF_8);
    }
    return Keys.hmacShaKeyFor(keyBytes);
  }
}
