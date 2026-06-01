package com.forestapp.dto;

import java.time.LocalDateTime;
import javax.validation.constraints.NotNull;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class MarkingVisitCreateRequest {

    @NotNull
    private Long requestId;

    private Long officialId;

    @NotNull
    private LocalDateTime scheduledAt;

    private String status;
}

