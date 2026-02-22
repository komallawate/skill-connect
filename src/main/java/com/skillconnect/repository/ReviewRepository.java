package com.skillconnect.repository;

import com.skillconnect.entity.Review;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface ReviewRepository extends JpaRepository<Review, Long> {

    List<Review> findByWorkerIdOrderByCreatedAtDesc(Long workerId);

    Optional<Review> findByBookingId(Long bookingId);

    @Query("SELECT AVG(r.rating) FROM Review r WHERE r.worker.id = :workerId")
    Double findAverageRatingByWorkerId(@Param("workerId") Long workerId);

    boolean existsByBookingId(Long bookingId);
}
