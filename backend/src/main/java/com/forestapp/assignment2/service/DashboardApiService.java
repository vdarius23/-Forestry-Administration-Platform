package com.forestapp.assignment2.service;

import com.forestapp.assignment2.domain.RequestStatus;
import com.forestapp.assignment2.dto.DashboardStatisticsResponse;
import com.forestapp.assignment2.model.AlertRecord;
import com.forestapp.assignment2.model.CuttingRequest;
import com.forestapp.assignment2.model.DemoUser;
import com.forestapp.assignment2.model.ExploitationLot;
import com.forestapp.assignment2.model.Forest;
import com.forestapp.assignment2.model.Stand;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import org.springframework.stereotype.Service;

@Service
public class DashboardApiService {

  private final Assignment2Store store;
  private final ForestApiService forestApiService;
  private final CuttingRequestApiService requestApiService;

  public DashboardApiService(
      Assignment2Store store,
      ForestApiService forestApiService,
      CuttingRequestApiService requestApiService) {
    this.store = store;
    this.forestApiService = forestApiService;
    this.requestApiService = requestApiService;
  }

  public DashboardStatisticsResponse getDashboard(DemoUser user) {
    List<Forest> forests =
        store.forests().stream().filter(forest -> forestApiService.canSeeForest(forest, user)).collect(java.util.stream.Collectors.toList());
    List<CuttingRequest> requests =
        store.requests().stream().filter(request -> requestApiService.canSeeRequest(request, user)).collect(java.util.stream.Collectors.toList());
    List<AlertRecord> alerts =
        store.alerts().stream()
            .filter(alert -> forests.stream().anyMatch(forest -> forest.getId().equals(alert.getForestId())))
            .collect(java.util.stream.Collectors.toList());
    List<ExploitationLot> lots =
        store.exploitationLots().stream()
            .filter(
                lot ->
                    forests.stream().anyMatch(forest -> forest.getId().equals(lot.getForestId())))
            .collect(java.util.stream.Collectors.toList());

    Map<String, Integer> requestsByStatus = countByStatus(requests);
    Map<String, Integer> alertsByCounty = countAlertsByCounty(alerts);
    Map<String, Double> volumeBySpecies = sumVolumeBySpecies(requests);

    int approvedRequests = 0;
    int pendingRequests = 0;
    for (CuttingRequest request : requests) {
      if (request.getStatus() == RequestStatus.APPROVED
          || request.getStatus() == RequestStatus.CUTTING_AUTHORIZED) {
        approvedRequests++;
      }
      if (request.getStatus() == RequestStatus.SUBMITTED
          || request.getStatus() == RequestStatus.UNDER_REVIEW
          || request.getStatus() == RequestStatus.MARKING_SCHEDULED) {
        pendingRequests++;
      }
    }

    double totalApprovedVolume = 0;
    for (ExploitationLot lot : lots) {
      totalApprovedVolume += lot.getApprovedVolume();
    }

    return DashboardStatisticsResponse.builder()
        .role(user.getRole())
        .totalForests(forests.size())
        .totalRequests(requests.size())
        .pendingRequests(pendingRequests)
        .totalApprovedVolume(totalApprovedVolume)
        .totalLots(lots.size())
        .totalAlerts(alerts.size())
        .approvedRequests(approvedRequests)
        .requestsByStatus(requestsByStatus)
        .alertsByCounty(alertsByCounty)
        .volumeBySpecies(volumeBySpecies)
        .build();
  }

  private Map<String, Integer> countByStatus(List<CuttingRequest> requests) {
    Map<String, Integer> values = new LinkedHashMap<String, Integer>();
    for (CuttingRequest request : requests) {
      String key = request.getStatus().name();
      values.put(key, values.containsKey(key) ? values.get(key) + 1 : 1);
    }
    return values;
  }

  private Map<String, Integer> countAlertsByCounty(List<AlertRecord> alerts) {
    Map<String, Integer> values = new LinkedHashMap<String, Integer>();
    for (AlertRecord alert : alerts) {
      String key = alert.getCounty();
      values.put(key, values.containsKey(key) ? values.get(key) + 1 : 1);
    }
    return values;
  }

  private Map<String, Double> sumVolumeBySpecies(List<CuttingRequest> requests) {
    Map<String, Double> values = new LinkedHashMap<String, Double>();
    for (CuttingRequest request : requests) {
      Forest forest = forestApiService.findForestOrThrow(request.getForestId());
      Stand stand = forestApiService.findStandOrThrow(forest, request.getStandId());
      String key = stand.getSpecies();
      values.put(
          key,
          values.containsKey(key)
              ? values.get(key) + request.getRequestedVolume()
              : request.getRequestedVolume());
    }
    return values;
  }
}
