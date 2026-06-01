package com.forestapp.repository;

import com.forestapp.entity.AlertSettings;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

public interface AlertSettingsRepository extends JpaRepository<AlertSettings, Long> {

    Optional<AlertSettings> findByUserId(Long userId);
}

