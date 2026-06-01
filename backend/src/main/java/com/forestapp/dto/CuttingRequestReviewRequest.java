package com.forestapp.dto;

import java.math.BigDecimal;
import javax.validation.constraints.DecimalMin;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class CuttingRequestReviewRequest {

    @DecimalMin("0.01")
    private BigDecimal adjustedVolume;

    private String reviewerNotes;
}

