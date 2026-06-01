package com.forestapp.assignment3.dto;

import java.util.List;
import lombok.Builder;
import lombok.Getter;

@Getter
@Builder
public class AdminAlertSettingsResponse {

    private final Long userId;
    private final String userName;
    private final String userEmail;
    private final Boolean notificationsEnabled;
    private final List<String> counties;
}
