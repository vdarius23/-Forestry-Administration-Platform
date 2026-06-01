package com.forestapp.assignment2.controller;

import com.forestapp.assignment2.dto.ForestResponse;
import com.forestapp.assignment2.dto.PagedResponse;
import com.forestapp.assignment2.model.DemoUser;
import com.forestapp.assignment2.service.DemoAuthService;
import com.forestapp.assignment2.service.ForestApiService;
import javax.servlet.http.HttpServletRequest;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/forests")
public class ForestController {

  private final DemoAuthService authService;
  private final ForestApiService forestApiService;

  public ForestController(DemoAuthService authService, ForestApiService forestApiService) {
    this.authService = authService;
    this.forestApiService = forestApiService;
  }

  @GetMapping
  public PagedResponse<ForestResponse> getForests(
      HttpServletRequest request,
      @RequestParam(defaultValue = "1") int page,
      @RequestParam(defaultValue = "6") int size) {
    DemoUser user = authService.requireUser(request);
    return forestApiService.getForests(user, page, size);
  }

  @GetMapping("/{id}")
  public ForestResponse getForest(@PathVariable Long id, HttpServletRequest request) {
    DemoUser user = authService.requireUser(request);
    return forestApiService.getForest(id, user);
  }
}
