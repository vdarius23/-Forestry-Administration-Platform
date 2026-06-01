package com.forestapp.dto;

import java.time.LocalDateTime;
import lombok.Builder;
import lombok.Getter;

@Getter
@Builder
public class MarkingVisitResponse {

    private final Long id;
    private final Long requestId;
    private final Long officialId;
    private final String officialName;
    private final LocalDateTime scheduledAt;
    private final String status;
}

