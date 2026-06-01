package com.forestapp.finalapp.dto;

import com.forestapp.enums.UserRole;
import javax.validation.constraints.Email;
import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;
import javax.validation.constraints.Size;
import lombok.Data;

@Data
public class RegisterRequest {
    @NotBlank
    @Size(min = 3, max = 80)
    private String name;

    @NotBlank
    @Email
    private String email;

    @NotBlank
    @Size(min = 10, max = 120)
    private String password;

    @NotBlank
    @Size(min = 6, max = 80)
    private String securityPhrase;

    @NotNull
    private UserRole role;

    @NotBlank
    private String inviteCode;
}
