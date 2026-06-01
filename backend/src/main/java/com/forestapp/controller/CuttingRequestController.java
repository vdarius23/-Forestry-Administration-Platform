package com.forestapp.controller;

import com.forestapp.dto.CuttingRequestCreateRequest;
import com.forestapp.dto.CuttingRequestResponse;
import com.forestapp.dto.CuttingRequestUpdateRequest;
import com.forestapp.dto.PagedResponse;
import com.forestapp.enums.RequestStatus;
import com.forestapp.security.SecurityUtils;
import com.forestapp.service.CuttingRequestService;
import java.util.List;
import javax.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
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

    private final CuttingRequestService cuttingRequestService;

    public CuttingRequestController(CuttingRequestService cuttingRequestService) {
        this.cuttingRequestService = cuttingRequestService;
    }

    @GetMapping
    public ResponseEntity<PagedResponse<CuttingRequestResponse>> getRequests(
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "6") int size,
            @RequestParam(required = false) RequestStatus status) {
        return ResponseEntity.ok(
                cuttingRequestService.getRequestsPage(
                        SecurityUtils.currentRole(),
                        SecurityUtils.currentUserId(),
                        page,
                        size,
                        status)
        );
    }

    @GetMapping("/{id}")
    public ResponseEntity<CuttingRequestResponse> getRequest(@PathVariable Long id) {
        return ResponseEntity.ok(
                cuttingRequestService.getRequest(id, SecurityUtils.currentRole(), SecurityUtils.currentUserId())
        );
    }

    @PostMapping
    @PreAuthorize("hasRole('CONTRACTOR')")
    public ResponseEntity<CuttingRequestResponse> createRequest(@Valid @RequestBody CuttingRequestCreateRequest request) {
        return ResponseEntity.ok(cuttingRequestService.createRequest(request, SecurityUtils.currentUserId()));
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasRole('CONTRACTOR')")
    public ResponseEntity<CuttingRequestResponse> updateRequest(@PathVariable Long id,
                                                                @Valid @RequestBody CuttingRequestUpdateRequest request) {
        return ResponseEntity.ok(cuttingRequestService.updateRequest(id, request, SecurityUtils.currentUserId()));
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('CONTRACTOR')")
    public ResponseEntity<Void> cancelRequest(@PathVariable Long id) {
        cuttingRequestService.cancelRequest(id, SecurityUtils.currentUserId());
        return ResponseEntity.noContent().build();
    }
}
