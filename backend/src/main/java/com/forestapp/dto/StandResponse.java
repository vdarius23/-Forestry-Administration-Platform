package com.forestapp.dto;

import java.math.BigDecimal;
import lombok.Builder;
import lombok.Getter;

@Getter
@Builder
public class StandResponse {

    private final Long id;
    private final String species;
    private final Integer age;
    private final BigDecimal area;
    private final BigDecimal allowedVolume;
    private final String interventionType;
}

