package com.forestapp.assignment2.controller;

import com.forestapp.assignment2.dto.SimulationControlRequest;
import com.forestapp.assignment2.dto.SimulationStatusResponse;
import com.forestapp.assignment2.domain.UserRole;
import com.forestapp.assignment2.model.DemoUser;
import com.forestapp.assignment2.service.DemoAuthService;
import com.forestapp.assignment2.service.RequestSimulationService;
import javax.servlet.http.HttpServletRequest;
import javax.validation.Valid;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/simulation/requests")
public class SimulationController {

  private final DemoAuthService authService;
  private final RequestSimulationService requestSimulationService;

  public SimulationController(
      DemoAuthService authService, RequestSimulationService requestSimulationService) {
    this.authService = authService;
    this.requestSimulationService = requestSimulationService;
  }

  @PostMapping("/start")
  public SimulationStatusResponse start(
      @Valid @RequestBody SimulationControlRequest request, HttpServletRequest servletRequest) {
    DemoUser user = authService.requireUser(servletRequest);
    authService.assertRole(
        user, UserRole.AUTHORITY, "Only authority users can start the fake request generator.");
    return requestSimulationService.start(request);
  }

  @PostMapping("/stop")
  public SimulationStatusResponse stop(HttpServletRequest servletRequest) {
    DemoUser user = authService.requireUser(servletRequest);
    authService.assertRole(
        user, UserRole.AUTHORITY, "Only authority users can stop the fake request generator.");
    return requestSimulationService.stop();
  }

  @GetMapping("/status")
  public SimulationStatusResponse status(HttpServletRequest servletRequest) {
    authService.requireUser(servletRequest);
    return requestSimulationService.status();
  }
}
