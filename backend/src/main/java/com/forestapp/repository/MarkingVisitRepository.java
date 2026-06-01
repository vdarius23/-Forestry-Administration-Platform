package com.forestapp.repository;

import com.forestapp.entity.MarkingVisit;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

public interface MarkingVisitRepository extends JpaRepository<MarkingVisit, Long> {

    List<MarkingVisit> findByOfficialIdOrderByScheduledAtDesc(Long officialId);

    List<MarkingVisit> findByRequestRequesterIdOrderByScheduledAtDesc(Long requesterId);

    List<MarkingVisit> findByRequestForestResponsibleOcolIdOrderByScheduledAtDesc(Long responsibleOcolId);
}

