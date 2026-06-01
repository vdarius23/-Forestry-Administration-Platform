package com.forestapp.assignment2.controller;

import com.forestapp.assignment2.dto.MarkingVisitCreateRequest;
import com.forestapp.assignment2.dto.MarkingVisitResponse;
import com.forestapp.assignment2.model.DemoUser;
import com.forestapp.assignment2.service.DemoAuthService;
import com.forestapp.assignment2.service.MarkingVisitApiService;
import java.util.List;
import javax.servlet.http.HttpServletRequest;
import javax.validation.Valid;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/marking-visits")
public class MarkingVisitController {

  private final DemoAuthService authService;
  private final MarkingVisitApiService markingVisitApiService;

  public MarkingVisitController(
      DemoAuthService authService, MarkingVisitApiService markingVisitApiService) {
    this.authService = authService;
    this.markingVisitApiService = markingVisitApiService;
  }

  @GetMapping
  public List<MarkingVisitResponse> getVisits(HttpServletRequest request) {
    DemoUser user = authService.requireUser(request);
    return markingVisitApiService.getVisits(user);
  }

  @PostMapping
  public MarkingVisitResponse createVisit(
      @Valid @RequestBody MarkingVisitCreateRequest payload, HttpServletRequest request) {
    DemoUser user = authService.requireUser(request);
    return markingVisitApiService.createVisit(payload, user);
  }
}
