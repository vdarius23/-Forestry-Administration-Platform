package com.forestapp.mapper;

import com.forestapp.dto.AlertResponse;
import com.forestapp.entity.Alert;
import org.springframework.stereotype.Component;

@Component
public class AlertMapper {

    public AlertResponse toResponse(Alert alert) {
        return AlertResponse.builder()
                .id(alert.getId())
                .forestId(alert.getForest().getId())
                .forestName(alert.getForest().getName())
                .county(alert.getCounty())
                .changeArea(alert.getChangeArea())
                .confidence(alert.getConfidence())
                .status(alert.getStatus())
                .createdAt(alert.getCreatedAt())
                .build();
    }
}

