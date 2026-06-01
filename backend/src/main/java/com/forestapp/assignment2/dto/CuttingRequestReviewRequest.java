package com.forestapp.assignment2.dto;

import javax.validation.constraints.Min;
import javax.validation.constraints.NotNull;
import lombok.Data;

@Data
public class CuttingRequestReviewRequest {
  @NotNull @Min(1) private Double adjustedVolume;
  private String reviewerNotes;
}
