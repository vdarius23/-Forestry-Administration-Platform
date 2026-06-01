package com.forestapp.assignment2.model;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class Stand {
  private Long id;
  private String species;
  private int age;
  private double area;
  private double allowedVolume;
  private String interventionType;
}
