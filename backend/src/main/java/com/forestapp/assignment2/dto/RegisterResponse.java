package com.forestapp.assignment2.dto;

import com.forestapp.assignment2.domain.UserRole;
import java.util.List;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class RegisterResponse {
  private Long userId;
  private String name;
  private String email;
  private UserRole role;
  private List<String> permissions;
  private String message;
}
