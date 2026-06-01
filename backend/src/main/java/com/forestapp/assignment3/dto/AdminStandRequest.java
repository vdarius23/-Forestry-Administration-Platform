package com.forestapp.assignment3.dto;

import java.math.BigDecimal;
import javax.validation.constraints.DecimalMin;
import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class AdminStandRequest {

    @NotNull
    private Long forestId;

    @NotBlank
    private String species;

    @NotNull
    private Integer age;

    @NotNull
    @DecimalMin("0.01")
    private BigDecimal area;

    @NotNull
    @DecimalMin("0.01")
    private BigDecimal allowedVolume;

    @NotBlank
    private String interventionType;
}
