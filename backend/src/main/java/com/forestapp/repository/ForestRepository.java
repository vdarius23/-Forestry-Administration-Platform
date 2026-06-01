package com.forestapp.repository;

import com.forestapp.entity.Forest;
import java.util.List;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ForestRepository extends JpaRepository<Forest, Long> {

    List<Forest> findByOwnerId(Long ownerId);

    Page<Forest> findByOwnerIdOrderByNameAsc(Long ownerId, Pageable pageable);

    List<Forest> findByResponsibleOcolId(Long responsibleOcolId);

    Page<Forest> findByResponsibleOcolIdOrderByNameAsc(Long responsibleOcolId, Pageable pageable);

    Page<Forest> findAllByOrderByNameAsc(Pageable pageable);
}
