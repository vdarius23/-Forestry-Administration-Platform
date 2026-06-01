package com.forestapp.security;

import com.forestapp.entity.AccessRole;
import com.forestapp.entity.Permission;
import com.forestapp.entity.User;
import com.forestapp.enums.AccessRoleCode;
import com.forestapp.enums.PermissionCode;
import com.forestapp.enums.UserRole;
import java.util.Collection;
import java.util.LinkedHashSet;
import java.util.Set;
import java.util.stream.Collectors;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;

public class AppUserPrincipal implements UserDetails {

    private final Long id;
    private final String name;
    private final String email;
    private final String password;
    private final UserRole role;
    private final Set<AccessRoleCode> accessRoles;
    private final Set<PermissionCode> permissions;

    public AppUserPrincipal(User user) {
        this.id = user.getId();
        this.name = user.getName();
        this.email = user.getEmail();
        this.password = user.getPassword();
        this.role = user.getRole();
        this.accessRoles = user.getAccessRoles().stream()
                .map(AccessRole::getCode)
                .collect(Collectors.toCollection(LinkedHashSet::new));
        this.permissions = user.getAccessRoles().stream()
                .flatMap(accessRole -> accessRole.getPermissions().stream())
                .map(Permission::getCode)
                .collect(Collectors.toCollection(LinkedHashSet::new));
    }

    public Long getId() {
        return id;
    }

    public String getFullName() {
        return name;
    }

    public UserRole getRole() {
        return role;
    }

    public Set<AccessRoleCode> getAccessRoles() {
        return accessRoles;
    }

    public Set<PermissionCode> getPermissions() {
        return permissions;
    }

    @Override
    public Collection<? extends GrantedAuthority> getAuthorities() {
        Set<String> authorities = new LinkedHashSet<String>();
        authorities.add("ROLE_" + role.name());
        for (AccessRoleCode accessRoleCode : accessRoles) {
            authorities.add("ACCESS_" + accessRoleCode.name());
        }
        for (PermissionCode permissionCode : permissions) {
            authorities.add("PERMISSION_" + permissionCode.name());
        }
        return authorities.stream()
                .map(SimpleGrantedAuthority::new)
                .collect(Collectors.toList());
    }

    @Override
    public String getPassword() {
        return password;
    }

    @Override
    public String getUsername() {
        return email;
    }

    @Override
    public boolean isAccountNonExpired() {
        return true;
    }

    @Override
    public boolean isAccountNonLocked() {
        return true;
    }

    @Override
    public boolean isCredentialsNonExpired() {
        return true;
    }

    @Override
    public boolean isEnabled() {
        return true;
    }
}
