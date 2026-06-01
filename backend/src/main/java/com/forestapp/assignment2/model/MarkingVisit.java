package com.forestapp.assignment2.model;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class MarkingVisit {
  private Long id;
  private Long requestId;
  private Long officialId;
  private String scheduledAt;
  private String status;
}
