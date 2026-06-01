package com.forestapp.dto;

import java.math.BigDecimal;
import javax.validation.constraints.DecimalMin;
import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class ForestCreateRequest {

    @NotBlank
    private String code;

    @NotBlank
    private String name;

    @NotBlank
    private String county;

    @NotBlank
    private String locality;

    @NotNull
    @DecimalMin("0.01")
    private BigDecimal area;

    @NotBlank
    private String protectionStatus;

    @NotNull
    private Long ownerId;

    @NotNull
    private Long responsibleOcolId;
}

