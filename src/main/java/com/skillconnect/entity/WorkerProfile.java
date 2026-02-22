package com.skillconnect.entity;

import com.skillconnect.enums.SkillCategory;
import jakarta.persistence.*;
import lombok.*;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

@Entity
@Table(name = "worker_profiles")
@Getter @Setter
@NoArgsConstructor @AllArgsConstructor
@Builder
public class WorkerProfile {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @OneToOne
    @JoinColumn(name = "user_id", nullable = false)
    private User user;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private SkillCategory skillCategory;

    @Column(columnDefinition = "TEXT")
    private String skillDescription;

    private Integer experienceYears;

    @Column(nullable = false, precision = 10, scale = 2)
    private BigDecimal dailyRate;

    private String village;

    private String district;

    private String state;

    private String pincode;

    @Column(nullable = false)
    private Boolean isVerified = false;

    @Column(nullable = false)
    private Boolean isAvailable = true;

    @Column(nullable = false, precision = 3, scale = 2)
    private Double averageRating = 0.0;

    @Column(nullable = false)
    private Integer totalReviews = 0;

    @Column(nullable = false)
    private Integer totalJobsCompleted = 0;

    @Column(name = "created_at")
    private LocalDateTime createdAt;

    @OneToMany(mappedBy = "worker", cascade = CascadeType.ALL)
    private List<Review> reviews;

    @PrePersist
    public void prePersist() {
        this.createdAt = LocalDateTime.now();
    }
}
