package com.forestapp.repository;

import com.forestapp.entity.Permission;
import com.forestapp.enums.PermissionCode;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

public interface PermissionRepository extends JpaRepository<Permission, Long> {

    Optional<Permission> findByCode(PermissionCode code);
}
