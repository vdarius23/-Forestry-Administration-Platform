package com.forestapp.dto;

import com.forestapp.enums.RequestStatus;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import lombok.Builder;
import lombok.Getter;

@Getter
@Builder
public class CuttingRequestResponse {

    private final Long id;
    private final Long forestId;
    private final String forestName;
    private final Long standId;
    private final String standSpecies;
    private final BigDecimal allowedVolume;
    private final Long requesterId;
    private final String requesterName;
    private final Long responsibleOcolId;
    private final String responsibleOcolName;
    private final BigDecimal requestedVolume;
    private final String reason;
    private final RequestStatus status;
    private final String reviewerNotes;
    private final LocalDateTime submittedAt;
    private final LocalDateTime updatedAt;
}

