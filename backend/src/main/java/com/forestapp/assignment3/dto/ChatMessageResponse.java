package com.forestapp.assignment3.dto;

import java.time.LocalDateTime;
import lombok.Builder;
import lombok.Getter;

@Getter
@Builder
public class ChatMessageResponse {

    private final String id;
    private final Long senderId;
    private final String senderName;
    private final String content;
    private final LocalDateTime createdAt;
    private final String storageMode;
}
