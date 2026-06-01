package com.forestapp.controller;

import com.forestapp.dto.CuttingRequestResponse;
import com.forestapp.dto.CuttingRequestReviewRequest;
import com.forestapp.dto.MarkingVisitCreateRequest;
import com.forestapp.dto.MarkingVisitResponse;
import com.forestapp.security.SecurityUtils;
import com.forestapp.service.CuttingRequestService;
import com.forestapp.service.MarkingVisitService;
import java.util.List;
import javax.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api")
public class OcolController {

    private final CuttingRequestService cuttingRequestService;
    private final MarkingVisitService markingVisitService;

    public OcolController(CuttingRequestService cuttingRequestService, MarkingVisitService markingVisitService) {
        this.cuttingRequestService = cuttingRequestService;
        this.markingVisitService = markingVisitService;
    }

    @PutMapping("/requests/{id}/approve")
    @PreAuthorize("hasRole('OCOL')")
    public ResponseEntity<CuttingRequestResponse> approve(@PathVariable Long id,
                                                          @RequestBody(required = false) CuttingRequestReviewRequest request) {
        return ResponseEntity.ok(cuttingRequestService.approveRequest(id, request, SecurityUtils.currentUserId()));
    }

    @PutMapping("/requests/{id}/reject")
    @PreAuthorize("hasRole('OCOL')")
    public ResponseEntity<CuttingRequestResponse> reject(@PathVariable Long id,
                                                         @RequestBody(required = false) CuttingRequestReviewRequest request) {
        return ResponseEntity.ok(cuttingRequestService.rejectRequest(id, request, SecurityUtils.currentUserId()));
    }

    @PutMapping("/requests/{id}/review")
    @PreAuthorize("hasRole('OCOL')")
    public ResponseEntity<CuttingRequestResponse> review(@PathVariable Long id,
                                                         @RequestBody(required = false) CuttingRequestReviewRequest request) {
        return ResponseEntity.ok(cuttingRequestService.markUnderReview(id, request, SecurityUtils.currentUserId()));
    }

    @PostMapping("/marking-visits")
    @PreAuthorize("hasRole('OCOL')")
    public ResponseEntity<MarkingVisitResponse> createVisit(@Valid @RequestBody MarkingVisitCreateRequest request) {
        return ResponseEntity.ok(markingVisitService.createVisit(request, SecurityUtils.currentUserId()));
    }

    @GetMapping("/marking-visits")
    public ResponseEntity<List<MarkingVisitResponse>> getVisits() {
        return ResponseEntity.ok(markingVisitService.getVisits(SecurityUtils.currentRole(), SecurityUtils.currentUserId()));
    }
}

