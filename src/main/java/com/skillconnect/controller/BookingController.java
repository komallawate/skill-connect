package com.skillconnect.controller;

import com.skillconnect.dto.BookingDto;
import com.skillconnect.enums.BookingStatus;
import com.skillconnect.service.BookingService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/bookings")
@SecurityRequirement(name = "bearerAuth")
@Tag(name = "Bookings", description = "Book workers, manage jobs and payments")
public class BookingController {

    private final BookingService bookingService;

    public BookingController(BookingService bookingService) {
        this.bookingService = bookingService;
    }

    @PostMapping
    @Operation(summary = "Create a new booking (CUSTOMER) - returns Razorpay order ID")
    public ResponseEntity<BookingDto.Response> createBooking(
            @Valid @RequestBody BookingDto.CreateRequest request,
            @AuthenticationPrincipal UserDetails userDetails) {
        return ResponseEntity.ok(bookingService.createBooking(request, userDetails.getUsername()));
    }

    @PostMapping("/verify-payment")
    @Operation(summary = "Verify Razorpay payment and confirm booking")
    public ResponseEntity<BookingDto.Response> verifyPayment(
            @Valid @RequestBody BookingDto.PaymentVerifyRequest request) {
        return ResponseEntity.ok(bookingService.verifyPayment(request));
    }

    @GetMapping("/my-bookings")
    @Operation(summary = "Get all bookings as a customer")
    public ResponseEntity<List<BookingDto.Response>> getMyBookingsAsCustomer(
            @AuthenticationPrincipal UserDetails userDetails) {
        return ResponseEntity.ok(bookingService.getMyBookingsAsCustomer(userDetails.getUsername()));
    }

    @GetMapping("/my-jobs")
    @Operation(summary = "Get all jobs assigned to me as a worker")
    public ResponseEntity<List<BookingDto.Response>> getMyJobsAsWorker(
            @AuthenticationPrincipal UserDetails userDetails) {
        return ResponseEntity.ok(bookingService.getMyBookingsAsWorker(userDetails.getUsername()));
    }

    @PatchMapping("/{id}/status")
    @Operation(summary = "Update booking status (CONFIRMED → IN_PROGRESS → COMPLETED / CANCELLED)")
    public ResponseEntity<BookingDto.Response> updateStatus(
            @PathVariable Long id,
            @RequestParam BookingStatus status,
            @AuthenticationPrincipal UserDetails userDetails) {
        return ResponseEntity.ok(bookingService.updateStatus(id, status, userDetails.getUsername()));
    }
}
