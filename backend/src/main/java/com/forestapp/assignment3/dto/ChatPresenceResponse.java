package com.forestapp.assignment3.dto;

import java.util.List;
import lombok.Builder;
import lombok.Getter;

@Getter
@Builder
public class ChatPresenceResponse {

    private final int activeCount;
    private final List<String> activeUsers;
    private final String storageMode;
}
