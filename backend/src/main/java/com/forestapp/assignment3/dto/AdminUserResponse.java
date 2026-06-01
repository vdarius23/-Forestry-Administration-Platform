package com.forestapp.assignment3.dto;

import com.forestapp.enums.UserRole;
import java.util.List;
import lombok.Builder;
import lombok.Getter;

@Getter
@Builder
public class AdminUserResponse {

    private final Long id;
    private final String name;
    private final String email;
    private final UserRole role;
    private final List<String> accessRoles;
    private final List<String> permissions;
}
