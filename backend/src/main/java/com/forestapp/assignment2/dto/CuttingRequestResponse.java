package com.forestapp.assignment2.dto;

import com.forestapp.assignment2.domain.RequestStatus;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class CuttingRequestResponse {
  private Long id;
  private Long forestId;
  private String forestName;
  private Long standId;
  private String standSpecies;
  private Long requesterId;
  private String requesterName;
  private String responsibleOcolName;
  private double requestedVolume;
  private double allowedVolume;
  private String reason;
  private RequestStatus status;
  private String submittedAt;
  private String updatedAt;
  private String reviewerNotes;
  private boolean generated;
}
