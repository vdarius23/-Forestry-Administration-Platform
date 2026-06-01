package com.forestapp.assignment2.controller;

import com.forestapp.assignment2.dto.ApiMessageResponse;
import com.forestapp.assignment2.dto.AuthSessionResponse;
import com.forestapp.assignment2.dto.LoginChallengeResponse;
import com.forestapp.assignment2.dto.LoginRequest;
import com.forestapp.assignment2.dto.LoginVerifyRequest;
import com.forestapp.assignment2.dto.PasswordRecoveryChallengeResponse;
import com.forestapp.assignment2.dto.PasswordRecoveryRequest;
import com.forestapp.assignment2.dto.PasswordResetRequest;
import com.forestapp.assignment2.dto.RegisterRequest;
import com.forestapp.assignment2.dto.RegisterResponse;
import com.forestapp.assignment2.service.DemoAuthService;
import javax.servlet.http.HttpServletRequest;
import javax.validation.Valid;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/auth")
public class AuthController {

  private final DemoAuthService authService;

  public AuthController(DemoAuthService authService) {
    this.authService = authService;
  }

  @PostMapping("/login")
  public LoginChallengeResponse login(@Valid @RequestBody LoginRequest request) {
    return authService.login(request);
  }

  @PostMapping("/login/verify")
  public AuthSessionResponse verifyLogin(@Valid @RequestBody LoginVerifyRequest request) {
    return authService.verifyLogin(request);
  }

  @PostMapping("/register")
  public RegisterResponse register(@Valid @RequestBody RegisterRequest request) {
    return authService.register(request);
  }

  @PostMapping("/password-recovery/request")
  public PasswordRecoveryChallengeResponse requestRecovery(
      @Valid @RequestBody PasswordRecoveryRequest request) {
    return authService.requestPasswordRecovery(request);
  }

  @PostMapping("/password-recovery/reset")
  public ApiMessageResponse resetPassword(@Valid @RequestBody PasswordResetRequest request) {
    return authService.resetPassword(request);
  }

  @GetMapping("/session")
  public AuthSessionResponse currentSession(HttpServletRequest request) {
    return authService.currentSession(request);
  }

  @PostMapping("/logout")
  public ApiMessageResponse logout(HttpServletRequest request) {
    return authService.logout(request);
  }
}
