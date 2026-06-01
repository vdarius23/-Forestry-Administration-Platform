package com.forestapp.assignment2.dto;

import com.forestapp.assignment2.domain.UserRole;
import java.util.Map;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class DashboardStatisticsResponse {
  private UserRole role;
  private int totalForests;
  private int totalRequests;
  private int pendingRequests;
  private double totalApprovedVolume;
  private int totalLots;
  private int totalAlerts;
  private int approvedRequests;
  private Map<String, Integer> requestsByStatus;
  private Map<String, Integer> alertsByCounty;
  private Map<String, Double> volumeBySpecies;
}
