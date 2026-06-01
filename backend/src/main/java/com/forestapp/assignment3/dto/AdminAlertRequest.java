package com.forestapp.assignment3.dto;

import com.forestapp.enums.AlertStatus;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import javax.validation.constraints.DecimalMin;
import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class AdminAlertRequest {

    @NotNull
    private Long forestId;

    @NotBlank
    private String county;

    @NotNull
    @DecimalMin("0.01")
    private BigDecimal changeArea;

    @NotNull
    @DecimalMin("0.01")
    private BigDecimal confidence;

    @NotNull
    private AlertStatus status;

    @NotNull
    private LocalDateTime createdAt;
}
