package com.forestapp.dto;

import java.math.BigDecimal;
import javax.validation.constraints.DecimalMin;
import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class CuttingRequestCreateRequest {

    @NotNull
    private Long forestId;

    @NotNull
    private Long standId;

    @NotNull
    @DecimalMin("0.01")
    private BigDecimal requestedVolume;

    @NotBlank
    private String reason;
}

