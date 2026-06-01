package com.forestapp.finalapp.dto;

import javax.validation.constraints.NotBlank;
import lombok.Data;

@Data
public class LoginVerifyRequest {
    @NotBlank
    private String challengeId;

    @NotBlank
    private String oneTimeCode;

    @NotBlank
    private String securityPhrase;
}
