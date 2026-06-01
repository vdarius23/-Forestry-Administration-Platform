package com.forestapp.assignment2.dto;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;
import lombok.Data;

@Data
public class MarkingVisitCreateRequest {
  @NotNull private Long requestId;
  @NotBlank private String scheduledAt;
  private String status;
}
