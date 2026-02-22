package com.skillconnect.repository;

import com.skillconnect.entity.WorkerProfile;
import com.skillconnect.enums.SkillCategory;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

@Repository
public interface WorkerProfileRepository extends JpaRepository<WorkerProfile, Long> {

    Optional<WorkerProfile> findByUserId(Long userId);

    // Search by skill and city (state)
    @Query("SELECT w FROM WorkerProfile w WHERE " +
           "(:skill IS NULL OR w.skillCategory = :skill) AND " +
           "(:state IS NULL OR LOWER(w.state) LIKE LOWER(CONCAT('%', :state, '%'))) AND " +
           "(:district IS NULL OR LOWER(w.district) LIKE LOWER(CONCAT('%', :district, '%'))) AND " +
           "(:minRate IS NULL OR w.dailyRate >= :minRate) AND " +
           "(:maxRate IS NULL OR w.dailyRate <= :maxRate) AND " +
           "w.isAvailable = true AND w.isVerified = true " +
           "ORDER BY w.averageRating DESC")
    List<WorkerProfile> searchWorkers(
            @Param("skill") SkillCategory skill,
            @Param("state") String state,
            @Param("district") String district,
            @Param("minRate") BigDecimal minRate,
            @Param("maxRate") BigDecimal maxRate
    );

    List<WorkerProfile> findByIsVerifiedFalse();

    List<WorkerProfile> findBySkillCategoryAndIsVerifiedTrue(SkillCategory skillCategory);

    long countByIsVerifiedTrue();

    long countBySkillCategory(SkillCategory skillCategory);
}
