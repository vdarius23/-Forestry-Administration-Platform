package com.forestapp.assignment2.dto;

import java.util.List;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class SimulationEventResponse {
  private String type;
  private String message;
  private int generatedCount;
  private List<Long> generatedRequestIds;
  private String generatedAt;
}
