package com.forestapp.assignment2.dto;

import javax.validation.constraints.Min;
import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;
import lombok.Data;

@Data
public class CuttingRequestCreateRequest {
  @NotNull private Long forestId;
  @NotNull private Long standId;
  @NotNull @Min(1) private Double requestedVolume;
  @NotBlank private String reason;
}
