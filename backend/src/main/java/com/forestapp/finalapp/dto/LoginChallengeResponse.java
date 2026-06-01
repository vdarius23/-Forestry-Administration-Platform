package com.forestapp.finalapp.dto;

import java.util.List;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class LoginChallengeResponse {
    private String challengeId;
    private String expiresAt;
    private String deliveryHint;
    private String securityPrompt;
    private List<String> requiredFactors;
    private String demoOneTimeCode;
}
