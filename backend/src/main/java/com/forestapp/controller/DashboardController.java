package com.forestapp.controller;

import com.forestapp.dto.DashboardStatisticsResponse;
import com.forestapp.security.SecurityUtils;
import com.forestapp.service.DashboardService;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/dashboard")
public class DashboardController {

    private final DashboardService dashboardService;

    public DashboardController(DashboardService dashboardService) {
        this.dashboardService = dashboardService;
    }

    @GetMapping
    public ResponseEntity<DashboardStatisticsResponse> currentDashboard() {
        switch (SecurityUtils.currentRole()) {
            case CONTRACTOR:
                return ResponseEntity.ok(dashboardService.getContractorStats(SecurityUtils.currentUserId()));
            case OCOL:
                return ResponseEntity.ok(dashboardService.getOcolStats(SecurityUtils.currentUserId()));
            case AUTHORITY:
            default:
                return ResponseEntity.ok(dashboardService.getAuthorityStats());
        }
    }

    @GetMapping("/contractor")
    @PreAuthorize("hasRole('CONTRACTOR')")
    public ResponseEntity<DashboardStatisticsResponse> contractorDashboard() {
        return ResponseEntity.ok(dashboardService.getContractorStats(SecurityUtils.currentUserId()));
    }

    @GetMapping("/ocol")
    @PreAuthorize("hasRole('OCOL')")
    public ResponseEntity<DashboardStatisticsResponse> ocolDashboard() {
        return ResponseEntity.ok(dashboardService.getOcolStats(SecurityUtils.currentUserId()));
    }

    @GetMapping("/authority")
    @PreAuthorize("hasRole('AUTHORITY')")
    public ResponseEntity<DashboardStatisticsResponse> authorityDashboard() {
        return ResponseEntity.ok(dashboardService.getAuthorityStats());
    }
}
