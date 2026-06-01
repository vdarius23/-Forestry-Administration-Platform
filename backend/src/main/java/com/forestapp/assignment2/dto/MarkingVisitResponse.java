package com.forestapp.assignment2.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class MarkingVisitResponse {
  private Long id;
  private Long requestId;
  private String officialName;
  private String scheduledAt;
  private String status;
  private String forestName;
}
