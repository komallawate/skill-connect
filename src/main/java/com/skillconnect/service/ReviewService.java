package com.skillconnect.service;

import com.skillconnect.dto.ReviewDto;
import com.skillconnect.entity.Booking;
import com.skillconnect.entity.Review;
import com.skillconnect.entity.User;
import com.skillconnect.entity.WorkerProfile;
import com.skillconnect.enums.BookingStatus;
import com.skillconnect.exception.BadRequestException;
import com.skillconnect.exception.ResourceAlreadyExistsException;
import com.skillconnect.exception.ResourceNotFoundException;
import com.skillconnect.repository.BookingRepository;
import com.skillconnect.repository.ReviewRepository;
import com.skillconnect.repository.UserRepository;
import com.skillconnect.repository.WorkerProfileRepository;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;

@Service
public class ReviewService {

    private final ReviewRepository reviewRepository;
    private final BookingRepository bookingRepository;
    private final UserRepository userRepository;
    private final WorkerProfileRepository workerProfileRepository;

    public ReviewService(ReviewRepository reviewRepository, BookingRepository bookingRepository,
                         UserRepository userRepository, WorkerProfileRepository workerProfileRepository) {
        this.reviewRepository = reviewRepository;
        this.bookingRepository = bookingRepository;
        this.userRepository = userRepository;
        this.workerProfileRepository = workerProfileRepository;
    }

    public ReviewDto.Response submitReview(ReviewDto.Request request, String customerEmail) {
        User customer = userRepository.findByEmail(customerEmail)
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));

        Booking booking = bookingRepository.findById(request.getBookingId())
                .orElseThrow(() -> new ResourceNotFoundException("Booking not found"));

        // Validate ownership
        if (!booking.getCustomer().getId().equals(customer.getId())) {
            throw new BadRequestException("You can only review your own bookings");
        }

        // Only completed bookings can be reviewed
        if (booking.getStatus() != BookingStatus.COMPLETED) {
            throw new BadRequestException("You can only review completed bookings");
        }

        // Prevent duplicate reviews
        if (reviewRepository.existsByBookingId(booking.getId())) {
            throw new ResourceAlreadyExistsException("You have already reviewed this booking");
        }

        WorkerProfile worker = booking.getWorker();

        Review review = Review.builder()
                .booking(booking)
                .customer(customer)
                .worker(worker)
                .rating(request.getRating())
                .comment(request.getComment())
                .build();

        reviewRepository.save(review);

        // Update worker's average rating
        Double newAvg = reviewRepository.findAverageRatingByWorkerId(worker.getId());
        worker.setAverageRating(newAvg != null ? Math.round(newAvg * 100.0) / 100.0 : 0.0);
        worker.setTotalReviews(worker.getTotalReviews() + 1);
        workerProfileRepository.save(worker);

        return mapToResponse(review);
    }

    public List<ReviewDto.Response> getWorkerReviews(Long workerId) {
        return reviewRepository.findByWorkerIdOrderByCreatedAtDesc(workerId)
                .stream().map(this::mapToResponse).collect(Collectors.toList());
    }

    private ReviewDto.Response mapToResponse(Review r) {
        ReviewDto.Response response = new ReviewDto.Response();
        response.setId(r.getId());
        response.setBookingId(r.getBooking().getId());
        response.setCustomerName(r.getCustomer().getName());
        response.setRating(r.getRating());
        response.setComment(r.getComment());
        response.setCreatedAt(r.getCreatedAt());
        return response;
    }
}
