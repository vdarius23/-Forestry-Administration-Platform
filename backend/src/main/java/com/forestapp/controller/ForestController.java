package com.forestapp.controller;

import com.forestapp.dto.ForestCreateRequest;
import com.forestapp.dto.ForestResponse;
import com.forestapp.dto.PagedResponse;
import com.forestapp.security.SecurityUtils;
import com.forestapp.service.ForestService;
import javax.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/forests")
public class ForestController {

    private final ForestService forestService;

    public ForestController(ForestService forestService) {
        this.forestService = forestService;
    }

    @GetMapping
    public ResponseEntity<PagedResponse<ForestResponse>> getForests(
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "6") int size) {
        return ResponseEntity.ok(
                forestService.getForestsPage(SecurityUtils.currentRole(), SecurityUtils.currentUserId(), page, size));
    }

    @GetMapping("/{id}")
    public ResponseEntity<ForestResponse> getForest(@PathVariable Long id) {
        return ResponseEntity.ok(forestService.getForest(id, SecurityUtils.currentRole(), SecurityUtils.currentUserId()));
    }

    @PostMapping
    @PreAuthorize("hasAnyRole('OCOL', 'AUTHORITY')")
    public ResponseEntity<ForestResponse> createForest(@Valid @RequestBody ForestCreateRequest request) {
        return ResponseEntity.ok(forestService.createForest(request));
    }
}
