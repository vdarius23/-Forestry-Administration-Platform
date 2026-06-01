package com.forestapp.assignment2.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class StandResponse {
  private Long id;
  private String species;
  private int age;
  private double area;
  private double allowedVolume;
  private String interventionType;
}
