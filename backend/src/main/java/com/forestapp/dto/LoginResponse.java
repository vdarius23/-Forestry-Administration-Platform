package com.forestapp.dto;

import com.forestapp.enums.UserRole;
import java.util.List;
import lombok.Builder;
import lombok.Getter;

@Getter
@Builder
public class LoginResponse {

    private final Long userId;
    private final String name;
    private final String email;
    private final UserRole role;
    private final List<String> accessRoles;
    private final List<String> permissions;
    private final String token;
}
