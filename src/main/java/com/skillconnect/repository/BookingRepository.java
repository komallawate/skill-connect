package com.skillconnect.repository;

import com.skillconnect.entity.Booking;
import com.skillconnect.enums.BookingStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

@Repository
public interface BookingRepository extends JpaRepository<Booking, Long> {

    List<Booking> findByCustomerIdOrderByCreatedAtDesc(Long customerId);

    List<Booking> findByWorkerIdOrderByCreatedAtDesc(Long workerId);

    List<Booking> findByStatus(BookingStatus status);

    Optional<Booking> findByRazorpayOrderId(String razorpayOrderId);

    // Check if worker is already booked on a date
    @Query("SELECT COUNT(b) > 0 FROM Booking b WHERE b.worker.id = :workerId " +
           "AND b.bookingDate = :date AND b.status NOT IN ('CANCELLED', 'REFUNDED')")
    boolean isWorkerBooked(@Param("workerId") Long workerId, @Param("date") LocalDate date);

    // Get bookings for reminder notifications
    @Query("SELECT b FROM Booking b WHERE b.bookingDate = :tomorrow AND b.status = 'CONFIRMED'")
    List<Booking> findBookingsForTomorrow(@Param("tomorrow") LocalDate tomorrow);

    long countByStatus(BookingStatus status);
}
