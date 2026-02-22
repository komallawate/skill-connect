package com.skillconnect.dto;

import jakarta.validation.constraints.*;
import lombok.Data;

import java.time.LocalDateTime;

public class ReviewDto {

    @Data
    public static class Request {
        @NotNull(message = "Booking ID is required")
        private Long bookingId;

        @NotNull @Min(1) @Max(5)
        private Integer rating;

        private String comment;
    }

    @Data
    public static class Response {
        private Long id;
        private Long bookingId;
        private String customerName;
        private Integer rating;
        private String comment;
        private LocalDateTime createdAt;
    }
}
