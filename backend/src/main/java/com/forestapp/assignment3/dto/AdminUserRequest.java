package com.forestapp.assignment3.dto;

import com.forestapp.enums.AccessRoleCode;
import com.forestapp.enums.UserRole;
import java.util.List;
import javax.validation.constraints.Email;
import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotEmpty;
import javax.validation.constraints.NotNull;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class AdminUserRequest {

    @NotBlank
    private String name;

    @NotBlank
    @Email
    private String email;

    private String password;

    private String securityPhrase;

    @NotNull
    private UserRole role;

    @NotEmpty
    private List<AccessRoleCode> accessRoles;
}
