package com.skillconnect.dto;

import com.skillconnect.enums.BookingStatus;
import com.skillconnect.enums.PaymentStatus;
import com.skillconnect.enums.SkillCategory;
import jakarta.validation.constraints.*;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

public class BookingDto {

    @Data
    public static class CreateRequest {
        @NotNull(message = "Worker ID is required")
        private Long workerId;

        @NotNull(message = "Booking date is required")
        @Future(message = "Booking date must be in the future")
        private LocalDate bookingDate;

        @Min(1) @Max(30)
        private Integer numberOfDays = 1;

        @NotBlank(message = "Work description is required")
        private String workDescription;

        @NotBlank(message = "Work address is required")
        private String workAddress;

        @NotBlank(message = "Work city is required")
        private String workCity;
    }

    @Data
    public static class Response {
        private Long id;
        private Long customerId;
        private String customerName;
        private String customerPhone;
        private Long workerId;
        private String workerName;
        private String workerPhone;
        private SkillCategory skillCategory;
        private LocalDate bookingDate;
        private Integer numberOfDays;
        private String workDescription;
        private String workAddress;
        private String workCity;
        private BigDecimal totalAmount;
        private BigDecimal advanceAmount;
        private BookingStatus status;
        private PaymentStatus paymentStatus;
        private String razorpayOrderId;
        private LocalDateTime createdAt;
    }

    @Data
    public static class PaymentVerifyRequest {
        @NotBlank
        private String razorpayOrderId;
        @NotBlank
        private String razorpayPaymentId;
        @NotBlank
        private String razorpaySignature;
    }
}
