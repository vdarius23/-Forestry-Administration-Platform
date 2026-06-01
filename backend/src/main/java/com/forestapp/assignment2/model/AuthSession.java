package com.forestapp.assignment2.model;

import com.forestapp.assignment2.domain.UserRole;
import java.time.Instant;
import java.util.List;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class AuthSession {
  private String sessionId;
  private Long userId;
  private String email;
  private UserRole role;
  private List<String> permissions;
  private Instant issuedAt;
  private Instant expiresAt;
  private Instant lastActivityAt;
}
