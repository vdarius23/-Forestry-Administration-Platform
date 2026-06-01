package com.forestapp.dto;

import java.math.BigDecimal;
import java.util.Map;
import lombok.Builder;
import lombok.Getter;

@Getter
@Builder
public class DashboardStatisticsResponse {

    private final Long totalForests;
    private final Long totalRequests;
    private final Long pendingRequests;
    private final Long approvedRequests;
    private final Long rejectedRequests;
    private final Long totalAlerts;
    private final Long totalLots;
    private final BigDecimal totalApprovedVolume;
    private final Map<String, Long> requestsByStatus;
    private final Map<String, Long> alertsByCounty;
    private final Map<String, BigDecimal> volumeBySpecies;
}
