package com.forestapp.mapper;

import com.forestapp.dto.CuttingRequestResponse;
import com.forestapp.entity.CuttingRequest;
import org.springframework.stereotype.Component;

@Component
public class CuttingRequestMapper {

    public CuttingRequestResponse toResponse(CuttingRequest request) {
        return CuttingRequestResponse.builder()
                .id(request.getId())
                .forestId(request.getForest().getId())
                .forestName(request.getForest().getName())
                .standId(request.getStand().getId())
                .standSpecies(request.getStand().getSpecies())
                .allowedVolume(request.getStand().getAllowedVolume())
                .requesterId(request.getRequester().getId())
                .requesterName(request.getRequester().getName())
                .responsibleOcolId(request.getForest().getResponsibleOcol().getId())
                .responsibleOcolName(request.getForest().getResponsibleOcol().getName())
                .requestedVolume(request.getRequestedVolume())
                .reason(request.getReason())
                .status(request.getStatus())
                .reviewerNotes(request.getReviewerNotes())
                .submittedAt(request.getSubmittedAt())
                .updatedAt(request.getUpdatedAt())
                .build();
    }
}

