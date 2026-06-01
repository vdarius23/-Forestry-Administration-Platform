package com.forestapp.controller;

import com.forestapp.dto.AlertResponse;
import com.forestapp.dto.AlertSettingsRequest;
import com.forestapp.dto.AlertSettingsResponse;
import com.forestapp.security.SecurityUtils;
import com.forestapp.service.AlertService;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.stream.Collectors;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/alerts")
@PreAuthorize("hasRole('AUTHORITY')")
public class AlertController {

    private final AlertService alertService;

    public AlertController(AlertService alertService) {
        this.alertService = alertService;
    }

    @GetMapping
    public ResponseEntity<List<AlertResponse>> getAlerts(@RequestParam(required = false) String counties) {
        List<String> countyFilters = counties == null || counties.trim().isEmpty()
                ? Collections.<String>emptyList()
                : Arrays.stream(counties.split(",")).map(String::trim).collect(Collectors.toList());
        return ResponseEntity.ok(alertService.getAlerts(countyFilters));
    }

    @GetMapping("/settings")
    public ResponseEntity<AlertSettingsResponse> getSettings() {
        return ResponseEntity.ok(alertService.getSettings(SecurityUtils.currentUserId()));
    }

    @PutMapping("/settings")
    public ResponseEntity<AlertSettingsResponse> updateSettings(@RequestBody AlertSettingsRequest request) {
        return ResponseEntity.ok(alertService.updateSettings(SecurityUtils.currentUserId(), request));
    }
}

