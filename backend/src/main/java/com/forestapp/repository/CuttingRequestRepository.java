package com.forestapp.repository;

import com.forestapp.entity.CuttingRequest;
import com.forestapp.enums.RequestStatus;
import java.util.List;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

public interface CuttingRequestRepository extends JpaRepository<CuttingRequest, Long> {

    List<CuttingRequest> findByRequesterIdOrderBySubmittedAtDesc(Long requesterId);

    Page<CuttingRequest> findByRequesterIdOrderBySubmittedAtDesc(Long requesterId, Pageable pageable);

    Page<CuttingRequest> findByRequesterIdAndStatusOrderBySubmittedAtDesc(Long requesterId,
                                                                          RequestStatus status,
                                                                          Pageable pageable);

    List<CuttingRequest> findByForestResponsibleOcolIdOrderBySubmittedAtDesc(Long responsibleOcolId);

    Page<CuttingRequest> findByForestResponsibleOcolIdOrderBySubmittedAtDesc(Long responsibleOcolId,
                                                                             Pageable pageable);

    Page<CuttingRequest> findByForestResponsibleOcolIdAndStatusOrderBySubmittedAtDesc(Long responsibleOcolId,
                                                                                       RequestStatus status,
                                                                                       Pageable pageable);

    List<CuttingRequest> findAllByOrderBySubmittedAtDesc();

    Page<CuttingRequest> findAllByOrderBySubmittedAtDesc(Pageable pageable);

    Page<CuttingRequest> findByStatusOrderBySubmittedAtDesc(RequestStatus status, Pageable pageable);
}
