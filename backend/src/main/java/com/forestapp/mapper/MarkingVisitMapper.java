package com.forestapp.mapper;

import com.forestapp.dto.MarkingVisitResponse;
import com.forestapp.entity.MarkingVisit;
import org.springframework.stereotype.Component;

@Component
public class MarkingVisitMapper {

    public MarkingVisitResponse toResponse(MarkingVisit visit) {
        return MarkingVisitResponse.builder()
                .id(visit.getId())
                .requestId(visit.getRequest().getId())
                .officialId(visit.getOfficial().getId())
                .officialName(visit.getOfficial().getName())
                .scheduledAt(visit.getScheduledAt())
                .status(visit.getStatus())
                .build();
    }
}

