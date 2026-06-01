package com.forestapp.repository;

import com.forestapp.entity.AccessRole;
import com.forestapp.enums.AccessRoleCode;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

public interface AccessRoleRepository extends JpaRepository<AccessRole, Long> {

    Optional<AccessRole> findByCode(AccessRoleCode code);
}
