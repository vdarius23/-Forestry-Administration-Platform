package com.forestapp.finalapp.dto;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.Size;
import lombok.Data;

@Data
public class PasswordResetRequest {
    @NotBlank
    private String recoveryId;

    @NotBlank
    private String recoveryCode;

    @NotBlank
    private String securityPhrase;

    @NotBlank
    @Size(min = 10, max = 120)
    private String newPassword;
}
