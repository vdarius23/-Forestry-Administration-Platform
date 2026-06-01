package com.forestapp.service;

import com.forestapp.dto.LoginRequest;
import com.forestapp.dto.LoginResponse;
import com.forestapp.entity.User;
import com.forestapp.exception.NotFoundException;
import com.forestapp.repository.UserRepository;
import com.forestapp.security.AppUserPrincipal;
import java.util.stream.Collectors;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.stereotype.Service;

@Service
public class AuthService {

    private final AuthenticationManager authenticationManager;
    private final UserRepository userRepository;
    private final JwtService jwtService;

    public AuthService(AuthenticationManager authenticationManager,
                       UserRepository userRepository,
                       JwtService jwtService) {
        this.authenticationManager = authenticationManager;
        this.userRepository = userRepository;
        this.jwtService = jwtService;
    }

    public LoginResponse login(LoginRequest request) {
        authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(request.getEmail(), request.getPassword())
        );

        User user = userRepository.findByEmail(request.getEmail())
                .orElseThrow(() -> new NotFoundException("User not found."));
        return buildResponse(user);
    }

    public LoginResponse currentSession(Long userId) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new NotFoundException("User not found."));
        return buildResponse(user);
    }

    private LoginResponse buildResponse(User user) {
        AppUserPrincipal principal = new AppUserPrincipal(user);

        return LoginResponse.builder()
                .userId(user.getId())
                .name(user.getName())
                .email(user.getEmail())
                .role(user.getRole())
                .accessRoles(principal.getAccessRoles().stream()
                        .map(Enum::name)
                        .collect(Collectors.toList()))
                .permissions(principal.getPermissions().stream()
                        .map(Enum::name)
                        .collect(Collectors.toList()))
                .token(jwtService.generateToken(principal))
                .build();
    }
}
