package com.forestapp.assignment2.model;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class AlertRecord {
  private Long id;
  private Long forestId;
  private String county;
  private double changeArea;
  private double confidence;
  private String status;
  private String createdAt;
}
