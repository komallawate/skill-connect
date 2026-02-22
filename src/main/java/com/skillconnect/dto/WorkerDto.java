package com.skillconnect.dto;

import com.skillconnect.enums.SkillCategory;
import jakarta.validation.constraints.*;
import lombok.Data;

import java.math.BigDecimal;

public class WorkerDto {

    @Data
    public static class ProfileRequest {
        @NotNull(message = "Skill category is required")
        private SkillCategory skillCategory;

        private String skillDescription;

        @Min(0) @Max(50)
        private Integer experienceYears;

        @NotNull @Positive(message = "Daily rate must be positive")
        private BigDecimal dailyRate;

        private String village;

        @NotBlank(message = "District is required")
        private String district;

        @NotBlank(message = "State is required")
        private String state;

        @Pattern(regexp = "^[1-9][0-9]{5}$", message = "Enter valid 6-digit pincode")
        private String pincode;
    }

    @Data
    public static class ProfileResponse {
        private Long id;
        private Long userId;
        private String workerName;
        private String phone;
        private SkillCategory skillCategory;
        private String skillDescription;
        private Integer experienceYears;
        private BigDecimal dailyRate;
        private String village;
        private String district;
        private String state;
        private String pincode;
        private Boolean isVerified;
        private Boolean isAvailable;
        private Double averageRating;
        private Integer totalReviews;
        private Integer totalJobsCompleted;
    }

    @Data
    public static class SearchRequest {
        private SkillCategory skill;
        private String state;
        private String district;
        private BigDecimal minRate;
        private BigDecimal maxRate;
    }
}
