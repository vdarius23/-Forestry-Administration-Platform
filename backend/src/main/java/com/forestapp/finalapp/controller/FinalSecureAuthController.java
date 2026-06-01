package com.forestapp.finalapp.controller;

import com.forestapp.finalapp.dto.ApiMessageResponse;
import com.forestapp.finalapp.dto.AuthSessionResponse;
import com.forestapp.finalapp.dto.LoginChallengeResponse;
import com.forestapp.finalapp.dto.LoginVerifyRequest;
import com.forestapp.finalapp.dto.PasswordRecoveryChallengeResponse;
import com.forestapp.finalapp.dto.PasswordRecoveryRequest;
import com.forestapp.finalapp.dto.PasswordResetRequest;
import com.forestapp.finalapp.dto.RegisterRequest;
import com.forestapp.finalapp.dto.RegisterResponse;
import com.forestapp.finalapp.service.FinalSecureAuthService;
import com.forestapp.dto.LoginRequest;
import com.forestapp.security.SecurityUtils;
import javax.servlet.http.HttpServletRequest;
import javax.validation.Valid;
import org.springframework.context.annotation.Profile;
import org.springframework.http.HttpHeaders;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/auth")
@Profile("final")
public class FinalSecureAuthController {

    private final FinalSecureAuthService authService;

    public FinalSecureAuthController(FinalSecureAuthService authService) {
        this.authService = authService;
    }

    @PostMapping("/login")
    public ResponseEntity<LoginChallengeResponse> startLogin(@Valid @RequestBody LoginRequest request) {
        return ResponseEntity.ok(authService.startLogin(request));
    }

    @PostMapping("/login/verify")
    public ResponseEntity<AuthSessionResponse> verifyLogin(@Valid @RequestBody LoginVerifyRequest request) {
        return ResponseEntity.ok(authService.verifyLogin(request));
    }

    @PostMapping("/register")
    public ResponseEntity<RegisterResponse> register(@Valid @RequestBody RegisterRequest request) {
        return ResponseEntity.ok(authService.register(request));
    }

    @PostMapping("/password-recovery/request")
    public ResponseEntity<PasswordRecoveryChallengeResponse> requestPasswordRecovery(
            @Valid @RequestBody PasswordRecoveryRequest request) {
        return ResponseEntity.ok(authService.beginPasswordRecovery(request));
    }

    @PostMapping("/password-recovery/reset")
    public ResponseEntity<ApiMessageResponse> resetPassword(@Valid @RequestBody PasswordResetRequest request) {
        return ResponseEntity.ok(authService.resetPassword(request));
    }

    @GetMapping("/session")
    public ResponseEntity<AuthSessionResponse> session(HttpServletRequest request) {
        return ResponseEntity.ok(
                authService.currentSession(SecurityUtils.currentUser(), extractToken(request)));
    }

    @PostMapping("/logout")
    public ResponseEntity<ApiMessageResponse> logout(HttpServletRequest request) {
        return ResponseEntity.ok(authService.logout(extractToken(request)));
    }

    private String extractToken(HttpServletRequest request) {
        String authorization = request.getHeader(HttpHeaders.AUTHORIZATION);
        if (authorization == null || !authorization.startsWith("Bearer ")) {
            return null;
        }
        return authorization.substring("Bearer ".length()).trim();
    }
}
