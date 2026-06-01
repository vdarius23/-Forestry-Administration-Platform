package com.forestapp.finalapp.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class PasswordRecoveryChallengeResponse {
    private String recoveryId;
    private String expiresAt;
    private String deliveryHint;
    private String demoRecoveryCode;
}
