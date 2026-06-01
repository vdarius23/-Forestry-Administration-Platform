package com.forestapp.dto;

import java.math.BigDecimal;
import java.util.List;
import lombok.Builder;
import lombok.Getter;

@Getter
@Builder
public class ForestResponse {

    private final Long id;
    private final String code;
    private final String name;
    private final String county;
    private final String locality;
    private final BigDecimal area;
    private final String protectionStatus;
    private final Long ownerId;
    private final String ownerName;
    private final Long responsibleOcolId;
    private final String responsibleOcolName;
    private final Integer standCount;
    private final BigDecimal totalAllowedVolume;
    private final List<StandResponse> stands;
}

