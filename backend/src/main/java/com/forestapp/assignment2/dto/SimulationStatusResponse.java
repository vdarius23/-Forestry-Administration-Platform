package com.forestapp.assignment2.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;

@Data
@Builder
@AllArgsConstructor
public class SimulationStatusResponse {
  private boolean running;
  private int batchSize;
  private long intervalMs;
}
