package com.forestapp.assignment2.controller;

import com.forestapp.assignment2.dto.ApiMessageResponse;
import com.forestapp.assignment2.dto.CuttingRequestCreateRequest;
import com.forestapp.assignment2.dto.CuttingRequestRejectRequest;
import com.forestapp.assignment2.dto.CuttingRequestResponse;
import com.forestapp.assignment2.dto.CuttingRequestReviewRequest;
import com.forestapp.assignment2.dto.CuttingRequestUpdateRequest;
import com.forestapp.assignment2.dto.PagedResponse;
import com.forestapp.assignment2.model.DemoUser;
import com.forestapp.assignment2.service.CuttingRequestApiService;
import com.forestapp.assignment2.service.DemoAuthService;
import javax.servlet.http.HttpServletRequest;
import javax.validation.Valid;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/requests")
public class CuttingRequestController {

  private final DemoAuthService authService;
  private final CuttingRequestApiService requestApiService;

  public CuttingRequestController(
      DemoAuthService authService, CuttingRequestApiService requestApiService) {
    this.authService = authService;
    this.requestApiService = requestApiService;
  }

  @GetMapping
  public PagedResponse<CuttingRequestResponse> getRequests(
      HttpServletRequest request,
      @RequestParam(defaultValue = "1") int page,
      @RequestParam(defaultValue = "6") int size) {
    DemoUser user = authService.requireUser(request);
    return requestApiService.getRequests(user, page, size);
  }

  @GetMapping("/{id}")
  public CuttingRequestResponse getRequest(@PathVariable Long id, HttpServletRequest request) {
    DemoUser user = authService.requireUser(request);
    return requestApiService.getRequest(id, user);
  }

  @PostMapping
  public CuttingRequestResponse createRequest(
      @Valid @RequestBody CuttingRequestCreateRequest payload, HttpServletRequest request) {
    DemoUser user = authService.requireUser(request);
    return requestApiService.createRequest(payload, user);
  }

  @PutMapping("/{id}")
  public CuttingRequestResponse updateRequest(
      @PathVariable Long id,
      @Valid @RequestBody CuttingRequestUpdateRequest payload,
      HttpServletRequest request) {
    DemoUser user = authService.requireUser(request);
    return requestApiService.updateRequest(id, payload, user);
  }

  @DeleteMapping("/{id}")
  public ApiMessageResponse deleteRequest(@PathVariable Long id, HttpServletRequest request) {
    DemoUser user = authService.requireUser(request);
    requestApiService.deleteRequest(id, user);
    return new ApiMessageResponse("Request deleted.");
  }

  @PutMapping("/{id}/review")
  public CuttingRequestResponse reviewRequest(
      @PathVariable Long id,
      @Valid @RequestBody CuttingRequestReviewRequest payload,
      HttpServletRequest request) {
    DemoUser user = authService.requireUser(request);
    return requestApiService.reviewRequest(id, payload, user);
  }

  @PutMapping("/{id}/approve")
  public CuttingRequestResponse approveRequest(
      @PathVariable Long id,
      @Valid @RequestBody CuttingRequestReviewRequest payload,
      HttpServletRequest request) {
    DemoUser user = authService.requireUser(request);
    return requestApiService.approveRequest(id, payload, user);
  }

  @PutMapping("/{id}/reject")
  public CuttingRequestResponse rejectRequest(
      @PathVariable Long id,
      @Valid @RequestBody CuttingRequestRejectRequest payload,
      HttpServletRequest request) {
    DemoUser user = authService.requireUser(request);
    return requestApiService.rejectRequest(id, payload, user);
  }
}
