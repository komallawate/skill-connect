package com.skillconnect.service;

import com.skillconnect.entity.Booking;
import com.skillconnect.repository.BookingRepository;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.util.List;

@Service
@Slf4j
public class SchedulerService {

    private final BookingRepository bookingRepository;
    private final EmailService emailService;

    public SchedulerService(BookingRepository bookingRepository, EmailService emailService) {
        this.bookingRepository = bookingRepository;
        this.emailService = emailService;
    }

    // Runs every day at 9:00 AM to send reminders for tomorrow's bookings
    @Scheduled(cron = "0 0 9 * * *")
    public void sendBookingReminders() {
        LocalDate tomorrow = LocalDate.now().plusDays(1);
        List<Booking> tomorrowBookings = bookingRepository.findBookingsForTomorrow(tomorrow);

        log.info("Sending reminders for {} bookings scheduled for {}", tomorrowBookings.size(), tomorrow);

        for (Booking booking : tomorrowBookings) {
            emailService.sendBookingReminderToWorker(
                    booking.getWorker().getUser().getEmail(),
                    booking.getWorker().getUser().getName(),
                    booking.getCustomer().getName(),
                    booking.getCustomer().getPhone(),
                    booking.getWorkAddress(),
                    booking.getId().toString()
            );
            log.info("Reminder sent to worker: {}", booking.getWorker().getUser().getName());
        }
    }
}
