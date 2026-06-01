package com.forestapp.dto;

import com.forestapp.enums.AlertStatus;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import lombok.Builder;
import lombok.Getter;

@Getter
@Builder
public class AlertResponse {

    private final Long id;
    private final Long forestId;
    private final String forestName;
    private final String county;
    private final BigDecimal changeArea;
    private final BigDecimal confidence;
    private final AlertStatus status;
    private final LocalDateTime createdAt;
}

