package com.forestapp.service;

import com.forestapp.dto.DashboardStatisticsResponse;
import com.forestapp.entity.Alert;
import com.forestapp.entity.CuttingRequest;
import com.forestapp.entity.ExploitationLot;
import com.forestapp.entity.Forest;
import com.forestapp.enums.RequestStatus;
import com.forestapp.repository.AlertRepository;
import com.forestapp.repository.CuttingRequestRepository;
import com.forestapp.repository.ExploitationLotRepository;
import com.forestapp.repository.ForestRepository;
import java.math.BigDecimal;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional(readOnly = true)
public class DashboardService {

    private final ForestRepository forestRepository;
    private final CuttingRequestRepository cuttingRequestRepository;
    private final AlertRepository alertRepository;
    private final ExploitationLotRepository exploitationLotRepository;

    public DashboardService(ForestRepository forestRepository,
                            CuttingRequestRepository cuttingRequestRepository,
                            AlertRepository alertRepository,
                            ExploitationLotRepository exploitationLotRepository) {
        this.forestRepository = forestRepository;
        this.cuttingRequestRepository = cuttingRequestRepository;
        this.alertRepository = alertRepository;
        this.exploitationLotRepository = exploitationLotRepository;
    }

    public DashboardStatisticsResponse getContractorStats(Long contractorId) {
        List<Forest> forests = forestRepository.findByOwnerId(contractorId);
        List<CuttingRequest> requests = cuttingRequestRepository.findByRequesterIdOrderBySubmittedAtDesc(contractorId);
        List<ExploitationLot> lots = exploitationLotRepository.findByContractorIdOrderByDeadlineAsc(contractorId);
        List<Alert> alerts = alertRepository.findAllByOrderByCreatedAtDesc().stream()
                .filter(alert -> alert.getForest().getOwner().getId().equals(contractorId))
                .collect(Collectors.toList());
        return buildStatistics(forests, requests, alerts, lots);
    }

    public DashboardStatisticsResponse getOcolStats(Long ocolUserId) {
        List<Forest> forests = forestRepository.findByResponsibleOcolId(ocolUserId);
        List<CuttingRequest> requests = cuttingRequestRepository.findByForestResponsibleOcolIdOrderBySubmittedAtDesc(ocolUserId);
        List<ExploitationLot> lots = exploitationLotRepository.findByForestResponsibleOcolIdOrderByDeadlineAsc(ocolUserId);
        List<Alert> alerts = alertRepository.findAllByOrderByCreatedAtDesc().stream()
                .filter(alert -> alert.getForest().getResponsibleOcol().getId().equals(ocolUserId))
                .collect(Collectors.toList());
        return buildStatistics(forests, requests, alerts, lots);
    }

    public DashboardStatisticsResponse getAuthorityStats() {
        return buildStatistics(
                forestRepository.findAll(),
                cuttingRequestRepository.findAllByOrderBySubmittedAtDesc(),
                alertRepository.findAllByOrderByCreatedAtDesc(),
                exploitationLotRepository.findAll()
        );
    }

    private DashboardStatisticsResponse buildStatistics(List<Forest> forests,
                                                        List<CuttingRequest> requests,
                                                        List<Alert> alerts,
                                                        List<ExploitationLot> lots) {
        Map<String, Long> requestsByStatus = requests.stream()
                .collect(Collectors.groupingBy(
                        request -> request.getStatus().name(),
                        LinkedHashMap::new,
                        Collectors.counting()
                ));

        Map<String, Long> alertsByCounty = alerts.stream()
                .collect(Collectors.groupingBy(Alert::getCounty, LinkedHashMap::new, Collectors.counting()));

        Map<String, BigDecimal> volumeBySpecies = requests.stream()
                .collect(Collectors.groupingBy(
                        request -> request.getStand().getSpecies(),
                        LinkedHashMap::new,
                        Collectors.reducing(BigDecimal.ZERO, CuttingRequest::getRequestedVolume, BigDecimal::add)
                ));

        long pendingRequests = requests.stream()
                .filter(request -> request.getStatus() == RequestStatus.SUBMITTED
                        || request.getStatus() == RequestStatus.UNDER_REVIEW
                        || request.getStatus() == RequestStatus.MARKING_SCHEDULED)
                .count();

        long approvedRequests = requests.stream()
                .filter(request -> request.getStatus() == RequestStatus.APPROVED
                        || request.getStatus() == RequestStatus.CUTTING_AUTHORIZED)
                .count();

        long rejectedRequests = requests.stream()
                .filter(request -> request.getStatus() == RequestStatus.REJECTED)
                .count();

        BigDecimal totalApprovedVolume = lots.stream()
                .map(ExploitationLot::getApprovedVolume)
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        return DashboardStatisticsResponse.builder()
                .totalForests((long) forests.size())
                .totalRequests((long) requests.size())
                .pendingRequests(pendingRequests)
                .approvedRequests(approvedRequests)
                .rejectedRequests(rejectedRequests)
                .totalAlerts((long) alerts.size())
                .totalLots((long) lots.size())
                .totalApprovedVolume(totalApprovedVolume)
                .requestsByStatus(requestsByStatus)
                .alertsByCounty(alertsByCounty)
                .volumeBySpecies(volumeBySpecies)
                .build();
    }
}

