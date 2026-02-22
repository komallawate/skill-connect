package com.skillconnect.controller;

import com.skillconnect.dto.ReviewDto;
import com.skillconnect.service.ReviewService;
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
@RequestMapping("/api/reviews")
@Tag(name = "Reviews", description = "Rate and review workers after job completion")
public class ReviewController {

    private final ReviewService reviewService;

    public ReviewController(ReviewService reviewService) {
        this.reviewService = reviewService;
    }

    @PostMapping
    @SecurityRequirement(name = "bearerAuth")
    @Operation(summary = "Submit a review for a completed booking")
    public ResponseEntity<ReviewDto.Response> submitReview(
            @Valid @RequestBody ReviewDto.Request request,
            @AuthenticationPrincipal UserDetails userDetails) {
        return ResponseEntity.ok(reviewService.submitReview(request, userDetails.getUsername()));
    }

    @GetMapping("/worker/{workerId}")
    @Operation(summary = "Get all reviews for a worker (public)")
    public ResponseEntity<List<ReviewDto.Response>> getWorkerReviews(@PathVariable Long workerId) {
        return ResponseEntity.ok(reviewService.getWorkerReviews(workerId));
    }
}
