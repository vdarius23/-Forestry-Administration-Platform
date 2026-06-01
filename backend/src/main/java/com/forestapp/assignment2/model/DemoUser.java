package com.forestapp.assignment2.model;

import com.forestapp.assignment2.domain.UserRole;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class DemoUser {
  private Long id;
  private String name;
  private String email;
  private String passwordHash;
  private String securityPhrase;
  private UserRole role;
}
