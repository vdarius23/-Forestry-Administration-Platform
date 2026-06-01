package com.forestapp.security;

import com.forestapp.enums.AccessRoleCode;
import com.forestapp.enums.PermissionCode;
import com.forestapp.enums.UserRole;
import com.forestapp.exception.ForbiddenOperationException;
import java.util.Set;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;

public final class SecurityUtils {

    private SecurityUtils() {
    }

    public static AppUserPrincipal currentUser() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        if (authentication == null || !(authentication.getPrincipal() instanceof AppUserPrincipal)) {
            throw new ForbiddenOperationException("Authenticated user context is unavailable.");
        }
        return (AppUserPrincipal) authentication.getPrincipal();
    }

    public static Long currentUserId() {
        return currentUser().getId();
    }

    public static UserRole currentRole() {
        return currentUser().getRole();
    }

    public static Set<AccessRoleCode> currentAccessRoles() {
        return currentUser().getAccessRoles();
    }

    public static Set<PermissionCode> currentPermissions() {
        return currentUser().getPermissions();
    }
}
