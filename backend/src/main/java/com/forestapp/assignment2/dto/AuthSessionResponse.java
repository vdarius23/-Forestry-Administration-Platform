package com.forestapp.assignment2.dto;

import com.forestapp.assignment2.domain.UserRole;
import java.util.List;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class AuthSessionResponse {
  private Long userId;
  private String name;
  private String email;
  private UserRole role;
  private List<String> permissions;
  private String token;
  private String sessionId;
  private String issuedAt;
  private String expiresAt;
  private String lastActivityAt;
  private long idleTimeoutMs;
}
