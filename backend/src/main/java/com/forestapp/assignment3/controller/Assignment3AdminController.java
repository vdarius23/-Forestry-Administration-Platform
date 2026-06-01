package com.forestapp.assignment3.controller;

import com.forestapp.assignment3.dto.AdminAlertRequest;
import com.forestapp.assignment3.dto.AdminAlertSettingsResponse;
import com.forestapp.assignment3.dto.AdminExploitationLotRequest;
import com.forestapp.assignment3.dto.AdminStandRequest;
import com.forestapp.assignment3.dto.AdminUserRequest;
import com.forestapp.assignment3.dto.AdminUserResponse;
import com.forestapp.assignment3.dto.Assignment3ReferenceDataResponse;
import com.forestapp.assignment3.service.Assignment3AdminService;
import com.forestapp.dto.AlertResponse;
import com.forestapp.dto.AlertSettingsRequest;
import com.forestapp.dto.AlertSettingsResponse;
import com.forestapp.dto.ExploitationLotResponse;
import com.forestapp.dto.ForestCreateRequest;
import com.forestapp.dto.ForestResponse;
import com.forestapp.dto.MarkingVisitCreateRequest;
import com.forestapp.dto.MarkingVisitResponse;
import com.forestapp.dto.StandResponse;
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
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/admin")
public class Assignment3AdminController {

    private final Assignment3AdminService assignment3AdminService;

    public Assignment3AdminController(Assignment3AdminService assignment3AdminService) {
        this.assignment3AdminService = assignment3AdminService;
    }

    @GetMapping("/users")
    @PreAuthorize("hasAuthority('PERMISSION_MANAGE_USERS')")
    public ResponseEntity<List<AdminUserResponse>> getUsers() {
        return ResponseEntity.ok(assignment3AdminService.getUsers());
    }

    @PostMapping("/users")
    @PreAuthorize("hasAuthority('PERMISSION_MANAGE_USERS')")
    public ResponseEntity<AdminUserResponse> createUser(@Valid @RequestBody AdminUserRequest request) {
        return ResponseEntity.ok(assignment3AdminService.createUser(request));
    }

    @PutMapping("/users/{id}")
    @PreAuthorize("hasAuthority('PERMISSION_MANAGE_USERS')")
    public ResponseEntity<AdminUserResponse> updateUser(@PathVariable Long id,
                                                        @Valid @RequestBody AdminUserRequest request) {
        return ResponseEntity.ok(assignment3AdminService.updateUser(id, request));
    }

    @DeleteMapping("/users/{id}")
    @PreAuthorize("hasAuthority('PERMISSION_MANAGE_USERS')")
    public ResponseEntity<Void> deleteUser(@PathVariable Long id) {
        assignment3AdminService.deleteUser(id);
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/reference-data")
    @PreAuthorize("hasAuthority('PERMISSION_MANAGE_SYSTEM_DATA')")
    public ResponseEntity<Assignment3ReferenceDataResponse> getReferenceData() {
        return ResponseEntity.ok(assignment3AdminService.getReferenceData());
    }

    @PutMapping("/forests/{id}")
    @PreAuthorize("hasAuthority('PERMISSION_MANAGE_SYSTEM_DATA')")
    public ResponseEntity<ForestResponse> updateForest(@PathVariable Long id,
                                                       @Valid @RequestBody ForestCreateRequest request) {
        return ResponseEntity.ok(assignment3AdminService.updateForest(id, request));
    }

    @DeleteMapping("/forests/{id}")
    @PreAuthorize("hasAuthority('PERMISSION_MANAGE_SYSTEM_DATA')")
    public ResponseEntity<Void> deleteForest(@PathVariable Long id) {
        assignment3AdminService.deleteForest(id);
        return ResponseEntity.noContent().build();
    }

    @PostMapping("/stands")
    @PreAuthorize("hasAuthority('PERMISSION_MANAGE_SYSTEM_DATA')")
    public ResponseEntity<StandResponse> createStand(@Valid @RequestBody AdminStandRequest request) {
        return ResponseEntity.ok(assignment3AdminService.createStand(request));
    }

    @PutMapping("/stands/{id}")
    @PreAuthorize("hasAuthority('PERMISSION_MANAGE_SYSTEM_DATA')")
    public ResponseEntity<StandResponse> updateStand(@PathVariable Long id,
                                                     @Valid @RequestBody AdminStandRequest request) {
        return ResponseEntity.ok(assignment3AdminService.updateStand(id, request));
    }

    @DeleteMapping("/stands/{id}")
    @PreAuthorize("hasAuthority('PERMISSION_MANAGE_SYSTEM_DATA')")
    public ResponseEntity<Void> deleteStand(@PathVariable Long id) {
        assignment3AdminService.deleteStand(id);
        return ResponseEntity.noContent().build();
    }

    @PutMapping("/marking-visits/{id}")
    @PreAuthorize("hasAuthority('PERMISSION_MANAGE_SYSTEM_DATA')")
    public ResponseEntity<MarkingVisitResponse> updateMarkingVisit(@PathVariable Long id,
                                                                   @Valid @RequestBody MarkingVisitCreateRequest request) {
        return ResponseEntity.ok(assignment3AdminService.updateMarkingVisit(id, request));
    }

    @DeleteMapping("/marking-visits/{id}")
    @PreAuthorize("hasAuthority('PERMISSION_MANAGE_SYSTEM_DATA')")
    public ResponseEntity<Void> deleteMarkingVisit(@PathVariable Long id) {
        assignment3AdminService.deleteMarkingVisit(id);
        return ResponseEntity.noContent().build();
    }

    @PostMapping("/exploitation-lots")
    @PreAuthorize("hasAuthority('PERMISSION_MANAGE_SYSTEM_DATA')")
    public ResponseEntity<ExploitationLotResponse> createExploitationLot(
            @Valid @RequestBody AdminExploitationLotRequest request) {
        return ResponseEntity.ok(assignment3AdminService.createExploitationLot(request));
    }

    @PutMapping("/exploitation-lots/{id}")
    @PreAuthorize("hasAuthority('PERMISSION_MANAGE_SYSTEM_DATA')")
    public ResponseEntity<ExploitationLotResponse> updateExploitationLot(
            @PathVariable Long id,
            @Valid @RequestBody AdminExploitationLotRequest request) {
        return ResponseEntity.ok(assignment3AdminService.updateExploitationLot(id, request));
    }

    @DeleteMapping("/exploitation-lots/{id}")
    @PreAuthorize("hasAuthority('PERMISSION_MANAGE_SYSTEM_DATA')")
    public ResponseEntity<Void> deleteExploitationLot(@PathVariable Long id) {
        assignment3AdminService.deleteExploitationLot(id);
        return ResponseEntity.noContent().build();
    }

    @PostMapping("/alerts")
    @PreAuthorize("hasAuthority('PERMISSION_MANAGE_SYSTEM_DATA')")
    public ResponseEntity<AlertResponse> createAlert(@Valid @RequestBody AdminAlertRequest request) {
        return ResponseEntity.ok(assignment3AdminService.createAlert(request));
    }

    @PutMapping("/alerts/{id}")
    @PreAuthorize("hasAuthority('PERMISSION_MANAGE_SYSTEM_DATA')")
    public ResponseEntity<AlertResponse> updateAlert(@PathVariable Long id,
                                                     @Valid @RequestBody AdminAlertRequest request) {
        return ResponseEntity.ok(assignment3AdminService.updateAlert(id, request));
    }

    @DeleteMapping("/alerts/{id}")
    @PreAuthorize("hasAuthority('PERMISSION_MANAGE_SYSTEM_DATA')")
    public ResponseEntity<Void> deleteAlert(@PathVariable Long id) {
        assignment3AdminService.deleteAlert(id);
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/alert-settings")
    @PreAuthorize("hasAuthority('PERMISSION_MANAGE_SYSTEM_DATA')")
    public ResponseEntity<List<AdminAlertSettingsResponse>> getAlertSettings() {
        return ResponseEntity.ok(assignment3AdminService.getAllAlertSettings());
    }

    @PutMapping("/alert-settings/{userId}")
    @PreAuthorize("hasAuthority('PERMISSION_MANAGE_SYSTEM_DATA')")
    public ResponseEntity<AlertSettingsResponse> updateAlertSettings(@PathVariable Long userId,
                                                                     @RequestBody AlertSettingsRequest request) {
        return ResponseEntity.ok(assignment3AdminService.updateAlertSettings(userId, request));
    }
}
