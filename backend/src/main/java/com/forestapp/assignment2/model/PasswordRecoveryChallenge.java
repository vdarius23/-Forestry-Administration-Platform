package com.forestapp.assignment2.model;

import java.time.Instant;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class PasswordRecoveryChallenge {
  private String recoveryId;
  private Long userId;
  private String recoveryCode;
  private Instant createdAt;
  private Instant expiresAt;
}
