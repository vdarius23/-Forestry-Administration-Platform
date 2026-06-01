package com.forestapp.assignment2.model;

import com.forestapp.assignment2.domain.RequestStatus;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class CuttingRequest {
  private Long id;
  private Long forestId;
  private Long standId;
  private Long requesterId;
  private double requestedVolume;
  private String reason;
  private RequestStatus status;
  private String submittedAt;
  private String updatedAt;
  private String reviewerNotes;
  private boolean generated;
}
