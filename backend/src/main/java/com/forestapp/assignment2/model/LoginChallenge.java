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
public class LoginChallenge {
  private String challengeId;
  private Long userId;
  private String oneTimeCode;
  private Instant createdAt;
  private Instant expiresAt;
}
