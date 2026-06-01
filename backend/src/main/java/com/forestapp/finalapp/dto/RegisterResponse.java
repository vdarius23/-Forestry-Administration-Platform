package com.forestapp.finalapp.dto;

import com.forestapp.enums.UserRole;
import java.util.List;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class RegisterResponse {
    private Long userId;
    private String name;
    private String email;
    private UserRole role;
    private List<String> accessRoles;
    private List<String> permissions;
    private String message;
}
