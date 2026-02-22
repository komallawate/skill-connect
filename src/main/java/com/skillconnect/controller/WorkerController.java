package com.skillconnect.controller;

import com.skillconnect.dto.WorkerDto;
import com.skillconnect.enums.SkillCategory;
import com.skillconnect.service.WorkerService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.util.List;

@RestController
@RequestMapping("/api/workers")
@Tag(name = "Workers", description = "Worker profile management and search")
public class WorkerController {

    private final WorkerService workerService;

    public WorkerController(WorkerService workerService) {
        this.workerService = workerService;
    }

    @PostMapping("/profile")
    @SecurityRequirement(name = "bearerAuth")
    @Operation(summary = "Create worker profile (WORKER role)")
    public ResponseEntity<WorkerDto.ProfileResponse> createProfile(
            @Valid @RequestBody WorkerDto.ProfileRequest request,
            @AuthenticationPrincipal UserDetails userDetails) {
        return ResponseEntity.ok(workerService.createProfile(request, userDetails.getUsername()));
    }

    @PutMapping("/profile")
    @SecurityRequirement(name = "bearerAuth")
    @Operation(summary = "Update worker profile")
    public ResponseEntity<WorkerDto.ProfileResponse> updateProfile(
            @Valid @RequestBody WorkerDto.ProfileRequest request,
            @AuthenticationPrincipal UserDetails userDetails) {
        return ResponseEntity.ok(workerService.updateProfile(request, userDetails.getUsername()));
    }

    @GetMapping("/profile/me")
    @SecurityRequirement(name = "bearerAuth")
    @Operation(summary = "Get my worker profile")
    public ResponseEntity<WorkerDto.ProfileResponse> getMyProfile(
            @AuthenticationPrincipal UserDetails userDetails) {
        return ResponseEntity.ok(workerService.getMyProfile(userDetails.getUsername()));
    }

    @GetMapping("/{id}")
    @Operation(summary = "Get worker by ID (public)")
    public ResponseEntity<WorkerDto.ProfileResponse> getWorkerById(@PathVariable Long id) {
        return ResponseEntity.ok(workerService.getWorkerById(id));
    }

    @GetMapping("/search")
    @Operation(summary = "Search workers by skill, location, price (public)")
    public ResponseEntity<List<WorkerDto.ProfileResponse>> searchWorkers(
            @RequestParam(required = false) SkillCategory skill,
            @RequestParam(required = false) String state,
            @RequestParam(required = false) String district,
            @RequestParam(required = false) BigDecimal minRate,
            @RequestParam(required = false) BigDecimal maxRate) {
        return ResponseEntity.ok(workerService.searchWorkers(skill, state, district, minRate, maxRate));
    }

    @PatchMapping("/availability")
    @SecurityRequirement(name = "bearerAuth")
    @Operation(summary = "Toggle worker availability ON/OFF")
    public ResponseEntity<String> toggleAvailability(@AuthenticationPrincipal UserDetails userDetails) {
        workerService.toggleAvailability(userDetails.getUsername());
        return ResponseEntity.ok("Availability updated successfully");
    }
}
