package com.forestapp.assignment2.dto;

import javax.validation.constraints.Max;
import javax.validation.constraints.Min;
import lombok.Data;

@Data
public class SimulationControlRequest {
  @Min(1)
  @Max(20)
  private int batchSize = 3;

  @Min(500)
  @Max(15000)
  private long intervalMs = 2500;
}
