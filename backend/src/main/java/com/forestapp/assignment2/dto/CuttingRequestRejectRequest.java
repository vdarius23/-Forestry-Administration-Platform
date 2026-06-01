package com.forestapp.assignment2.dto;

import javax.validation.constraints.NotBlank;
import lombok.Data;

@Data
public class CuttingRequestRejectRequest {
  @NotBlank private String reviewerNotes;
}
