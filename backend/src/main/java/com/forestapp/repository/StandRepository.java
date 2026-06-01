package com.forestapp.repository;

import com.forestapp.entity.Stand;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

public interface StandRepository extends JpaRepository<Stand, Long> {

    List<Stand> findByForestId(Long forestId);
}

