package com.skillconnect.controller;

import com.skillconnect.dto.BookingDto;
import com.skillconnect.dto.DashboardDto;
import com.skillconnect.dto.WorkerDto;
import com.skillconnect.service.AdminService;
import com.skillconnect.service.BookingService;
import com.skillconnect.service.WorkerService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/admin")
@SecurityRequirement(name = "bearerAuth")
@Tag(name = "Admin", description = "Admin panel - verify workers, view all bookings")
public class AdminController {

    private final AdminService adminService;
    private final WorkerService workerService;
    private final BookingService bookingService;

    public AdminController(AdminService adminService, WorkerService workerService,
                           BookingService bookingService) {
        this.adminService = adminService;
        this.workerService = workerService;
        this.bookingService = bookingService;
    }

    @GetMapping("/dashboard")
    @Operation(summary = "Get admin dashboard statistics")
    public ResponseEntity<DashboardDto> getDashboard() {
        return ResponseEntity.ok(adminService.getDashboard());
    }

    @GetMapping("/workers/pending-verification")
    @Operation(summary = "Get all workers awaiting admin verification")
    public ResponseEntity<List<WorkerDto.ProfileResponse>> getPendingVerifications() {
        return ResponseEntity.ok(workerService.getPendingVerifications());
    }

    @PatchMapping("/workers/{workerId}/verify")
    @Operation(summary = "Verify a worker profile (gives them the Trust Badge)")
    public ResponseEntity<WorkerDto.ProfileResponse> verifyWorker(@PathVariable Long workerId) {
        return ResponseEntity.ok(workerService.verifyWorker(workerId));
    }

    @GetMapping("/bookings")
    @Operation(summary = "Get all bookings in the system")
    public ResponseEntity<List<BookingDto.Response>> getAllBookings() {
        return ResponseEntity.ok(bookingService.getAllBookings());
    }
}
