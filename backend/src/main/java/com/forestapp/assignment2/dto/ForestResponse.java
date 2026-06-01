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
public class ForestResponse {
  private Long id;
  private String code;
  private String name;
  private String county;
  private String locality;
  private double area;
  private String protectionStatus;
  private Long ownerId;
  private Long responsibleOcolId;
  private String ownerName;
  private String responsibleOcolName;
  private int standCount;
  private double totalAllowedVolume;
  private List<StandResponse> stands;
}
