package com.forestapp.dto;

import java.util.List;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class AlertSettingsRequest {

    private Boolean notificationsEnabled;
    private List<String> counties;
}

