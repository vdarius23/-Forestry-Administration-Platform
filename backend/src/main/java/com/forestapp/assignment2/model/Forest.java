package com.forestapp.assignment2.model;

import java.util.ArrayList;
import java.util.List;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class Forest {
  private Long id;
  private String code;
  private String name;
  private String county;
  private String locality;
  private double area;
  private String protectionStatus;
  private Long ownerId;
  private Long responsibleOcolId;
  @Builder.Default private List<Stand> stands = new ArrayList<Stand>();
}
