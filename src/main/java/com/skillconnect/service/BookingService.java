package com.skillconnect.service;

import com.skillconnect.dto.BookingDto;
import com.skillconnect.entity.Booking;
import com.skillconnect.entity.User;
import com.skillconnect.entity.WorkerProfile;
import com.skillconnect.enums.BookingStatus;
import com.skillconnect.enums.PaymentStatus;
import com.skillconnect.exception.BadRequestException;
import com.skillconnect.exception.ResourceNotFoundException;
import com.skillconnect.repository.BookingRepository;
import com.skillconnect.repository.UserRepository;
import com.skillconnect.repository.WorkerProfileRepository;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

@Service
public class BookingService {

    private final BookingRepository bookingRepository;
    private final UserRepository userRepository;
    private final WorkerProfileRepository workerProfileRepository;
    private final EmailService emailService;

    @Value("${app.booking.advance.percent:20}")
    private int advancePercent;

    public BookingService(BookingRepository bookingRepository, UserRepository userRepository,
                          WorkerProfileRepository workerProfileRepository, EmailService emailService) {
        this.bookingRepository = bookingRepository;
        this.userRepository = userRepository;
        this.workerProfileRepository = workerProfileRepository;
        this.emailService = emailService;
    }

    public BookingDto.Response createBooking(BookingDto.CreateRequest request, String customerEmail) {
        User customer = getUserByEmail(customerEmail);

        WorkerProfile worker = workerProfileRepository.findById(request.getWorkerId())
                .orElseThrow(() -> new ResourceNotFoundException("Worker not found"));

        if (!worker.getIsVerified()) {
            throw new BadRequestException("This worker is not yet verified by admin");
        }

        if (!worker.getIsAvailable()) {
            throw new BadRequestException("This worker is currently not available for bookings");
        }

        // Check if worker is already booked on this date
        if (bookingRepository.isWorkerBooked(worker.getId(), request.getBookingDate())) {
            throw new BadRequestException("Worker is already booked on " + request.getBookingDate());
        }

        // Calculate amounts
        int days = request.getNumberOfDays() != null ? request.getNumberOfDays() : 1;
        BigDecimal totalAmount = worker.getDailyRate().multiply(BigDecimal.valueOf(days));
        BigDecimal advanceAmount = totalAmount
                .multiply(BigDecimal.valueOf(advancePercent))
                .divide(BigDecimal.valueOf(100), 2, RoundingMode.HALF_UP);

        // Simulate Razorpay order creation (in production, call Razorpay API)
        String razorpayOrderId = "order_" + UUID.randomUUID().toString().replace("-", "").substring(0, 16);

        Booking booking = Booking.builder()
                .customer(customer)
                .worker(worker)
                .bookingDate(request.getBookingDate())
                .numberOfDays(days)
                .workDescription(request.getWorkDescription())
                .workAddress(request.getWorkAddress())
                .workCity(request.getWorkCity())
                .totalAmount(totalAmount)
                .advanceAmount(advanceAmount)
                .status(BookingStatus.PENDING)
                .paymentStatus(PaymentStatus.PENDING)
                .razorpayOrderId(razorpayOrderId)
                .build();

        return mapToResponse(bookingRepository.save(booking));
    }

    public BookingDto.Response verifyPayment(BookingDto.PaymentVerifyRequest request) {
        Booking booking = bookingRepository.findByRazorpayOrderId(request.getRazorpayOrderId())
                .orElseThrow(() -> new ResourceNotFoundException("Booking not found for order: " + request.getRazorpayOrderId()));

        // In production, verify Razorpay signature here using HMAC SHA256
        // String generatedSignature = hmacSHA256(orderId + "|" + paymentId, razorpaySecret);
        // For demo: we simulate successful payment verification

        booking.setRazorpayPaymentId(request.getRazorpayPaymentId());
        booking.setPaymentStatus(PaymentStatus.PAID);
        booking.setStatus(BookingStatus.CONFIRMED);
        bookingRepository.save(booking);

        // Send email notifications to both parties
        User customer = booking.getCustomer();
        WorkerProfile worker = booking.getWorker();

        emailService.sendBookingConfirmationToCustomer(
                customer.getEmail(), customer.getName(),
                worker.getUser().getName(), worker.getSkillCategory().name(),
                booking.getBookingDate().toString(), booking.getWorkAddress(),
                booking.getId().toString(), booking.getAdvanceAmount().doubleValue()
        );

        emailService.sendBookingNotificationToWorker(
                worker.getUser().getEmail(), worker.getUser().getName(),
                customer.getName(), customer.getPhone(),
                booking.getBookingDate().toString(), booking.getWorkAddress(),
                booking.getWorkDescription(), booking.getId().toString()
        );

        return mapToResponse(booking);
    }

    public List<BookingDto.Response> getMyBookingsAsCustomer(String email) {
        User customer = getUserByEmail(email);
        return bookingRepository.findByCustomerIdOrderByCreatedAtDesc(customer.getId())
                .stream().map(this::mapToResponse).collect(Collectors.toList());
    }

    public List<BookingDto.Response> getMyBookingsAsWorker(String email) {
        User user = getUserByEmail(email);
        com.skillconnect.entity.WorkerProfile profile = workerProfileRepository.findByUserId(user.getId())
                .orElseThrow(() -> new ResourceNotFoundException("Worker profile not found"));
        return bookingRepository.findByWorkerIdOrderByCreatedAtDesc(profile.getId())
                .stream().map(this::mapToResponse).collect(Collectors.toList());
    }

    public BookingDto.Response updateStatus(Long bookingId, BookingStatus newStatus, String email) {
        Booking booking = bookingRepository.findById(bookingId)
                .orElseThrow(() -> new ResourceNotFoundException("Booking not found: " + bookingId));

        booking.setStatus(newStatus);

        if (newStatus == BookingStatus.COMPLETED) {
            WorkerProfile worker = booking.getWorker();
            worker.setTotalJobsCompleted(worker.getTotalJobsCompleted() + 1);
            workerProfileRepository.save(worker);
        }

        if (newStatus == BookingStatus.CANCELLED) {
            booking.setPaymentStatus(PaymentStatus.REFUNDED);
            // Send cancellation email
            emailService.sendCancellationEmail(
                    booking.getCustomer().getEmail(),
                    booking.getCustomer().getName(),
                    booking.getId().toString(),
                    booking.getAdvanceAmount().doubleValue()
            );
        }

        return mapToResponse(bookingRepository.save(booking));
    }

    public List<BookingDto.Response> getAllBookings() {
        return bookingRepository.findAll()
                .stream().map(this::mapToResponse).collect(Collectors.toList());
    }

    private User getUserByEmail(String email) {
        return userRepository.findByEmail(email)
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));
    }

    public BookingDto.Response mapToResponse(Booking b) {
        BookingDto.Response r = new BookingDto.Response();
        r.setId(b.getId());
        r.setCustomerId(b.getCustomer().getId());
        r.setCustomerName(b.getCustomer().getName());
        r.setCustomerPhone(b.getCustomer().getPhone());
        r.setWorkerId(b.getWorker().getId());
        r.setWorkerName(b.getWorker().getUser().getName());
        r.setWorkerPhone(b.getWorker().getUser().getPhone());
        r.setSkillCategory(b.getWorker().getSkillCategory());
        r.setBookingDate(b.getBookingDate());
        r.setNumberOfDays(b.getNumberOfDays());
        r.setWorkDescription(b.getWorkDescription());
        r.setWorkAddress(b.getWorkAddress());
        r.setWorkCity(b.getWorkCity());
        r.setTotalAmount(b.getTotalAmount());
        r.setAdvanceAmount(b.getAdvanceAmount());
        r.setStatus(b.getStatus());
        r.setPaymentStatus(b.getPaymentStatus());
        r.setRazorpayOrderId(b.getRazorpayOrderId());
        r.setCreatedAt(b.getCreatedAt());
        return r;
    }
}
