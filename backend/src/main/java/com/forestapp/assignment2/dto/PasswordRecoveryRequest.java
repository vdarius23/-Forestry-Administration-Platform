package com.forestapp.assignment2.dto;

import javax.validation.constraints.Email;
import javax.validation.constraints.NotBlank;
import lombok.Data;

@Data
public class PasswordRecoveryRequest {
  @NotBlank
  @Email
  private String email;
}
