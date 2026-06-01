package com.forestapp.assignment2.controller;

import com.forestapp.assignment2.dto.DashboardStatisticsResponse;
import com.forestapp.assignment2.model.DemoUser;
import com.forestapp.assignment2.service.DashboardApiService;
import com.forestapp.assignment2.service.DemoAuthService;
import javax.servlet.http.HttpServletRequest;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/dashboard")
public class DashboardController {

  private final DemoAuthService authService;
  private final DashboardApiService dashboardApiService;

  public DashboardController(
      DemoAuthService authService, DashboardApiService dashboardApiService) {
    this.authService = authService;
    this.dashboardApiService = dashboardApiService;
  }

  @GetMapping
  public DashboardStatisticsResponse getDashboard(HttpServletRequest request) {
    DemoUser user = authService.requireUser(request);
    return dashboardApiService.getDashboard(user);
  }
}
