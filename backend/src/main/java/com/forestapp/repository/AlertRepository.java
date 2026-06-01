package com.forestapp.repository;

import com.forestapp.entity.Alert;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

public interface AlertRepository extends JpaRepository<Alert, Long> {

    List<Alert> findAllByOrderByCreatedAtDesc();

    List<Alert> findByCountyInOrderByCreatedAtDesc(List<String> counties);
}

