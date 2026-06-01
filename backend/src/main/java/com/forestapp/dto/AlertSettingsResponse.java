package com.forestapp.dto;

import java.util.List;
import lombok.Builder;
import lombok.Getter;

@Getter
@Builder
public class AlertSettingsResponse {

    private final Boolean notificationsEnabled;
    private final List<String> counties;
}

