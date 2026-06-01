package com.forestapp.service;

import com.forestapp.dto.AlertResponse;
import com.forestapp.dto.AlertSettingsRequest;
import com.forestapp.dto.AlertSettingsResponse;
import com.forestapp.entity.Alert;
import com.forestapp.entity.AlertSettings;
import com.forestapp.entity.User;
import com.forestapp.exception.NotFoundException;
import com.forestapp.mapper.AlertMapper;
import com.forestapp.repository.AlertRepository;
import com.forestapp.repository.AlertSettingsRepository;
import com.forestapp.repository.UserRepository;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.stream.Collectors;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional
public class AlertService {

    private final AlertRepository alertRepository;
    private final AlertSettingsRepository alertSettingsRepository;
    private final UserRepository userRepository;
    private final AlertMapper alertMapper;

    public AlertService(AlertRepository alertRepository,
                        AlertSettingsRepository alertSettingsRepository,
                        UserRepository userRepository,
                        AlertMapper alertMapper) {
        this.alertRepository = alertRepository;
        this.alertSettingsRepository = alertSettingsRepository;
        this.userRepository = userRepository;
        this.alertMapper = alertMapper;
    }

    @Transactional(readOnly = true)
    public List<AlertResponse> getAlerts(List<String> counties) {
        List<Alert> alerts = counties == null || counties.isEmpty()
                ? alertRepository.findAllByOrderByCreatedAtDesc()
                : alertRepository.findByCountyInOrderByCreatedAtDesc(counties);
        return alerts.stream().map(alertMapper::toResponse).collect(Collectors.toList());
    }

    @Transactional(readOnly = true)
    public AlertSettingsResponse getSettings(Long userId) {
        AlertSettings settings = alertSettingsRepository.findByUserId(userId)
                .orElse(AlertSettings.builder()
                        .notificationsEnabled(Boolean.TRUE)
                        .selectedCounties("")
                        .build());
        return mapSettings(settings);
    }

    public AlertSettingsResponse updateSettings(Long userId, AlertSettingsRequest payload) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new NotFoundException("User not found."));

        AlertSettings settings = alertSettingsRepository.findByUserId(userId)
                .orElse(AlertSettings.builder()
                        .user(user)
                        .notificationsEnabled(Boolean.TRUE)
                        .selectedCounties("")
                        .build());

        settings.setNotificationsEnabled(payload.getNotificationsEnabled() == null
                ? Boolean.TRUE
                : payload.getNotificationsEnabled());
        settings.setSelectedCounties(payload.getCounties() == null
                ? ""
                : payload.getCounties().stream().collect(Collectors.joining(",")));

        return mapSettings(alertSettingsRepository.save(settings));
    }

    private AlertSettingsResponse mapSettings(AlertSettings settings) {
        List<String> counties = new ArrayList<String>();
        if (settings.getSelectedCounties() != null && !settings.getSelectedCounties().trim().isEmpty()) {
            counties = Arrays.asList(settings.getSelectedCounties().split(","));
        }
        return AlertSettingsResponse.builder()
                .notificationsEnabled(settings.getNotificationsEnabled())
                .counties(counties)
                .build();
    }
}
