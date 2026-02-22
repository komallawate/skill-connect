package com.skillconnect.service;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;

@Service
@Slf4j
public class EmailService {

    private final JavaMailSender mailSender;

    public EmailService(JavaMailSender mailSender) {
        this.mailSender = mailSender;
    }

    @Async
    public void sendEmail(String to, String subject, String body) {
        try {
            SimpleMailMessage message = new SimpleMailMessage();
            message.setTo(to);
            message.setSubject(subject);
            message.setText(body);
            message.setFrom("noreply@skillconnect.in");
            mailSender.send(message);
            log.info("Email sent to: {}", to);
        } catch (Exception e) {
            log.error("Failed to send email to {}: {}", to, e.getMessage());
        }
    }

    public void sendBookingConfirmationToCustomer(String customerEmail, String customerName,
                                                   String workerName, String skill,
                                                   String bookingDate, String workAddress,
                                                   String bookingId, double advanceAmount) {
        String subject = "✅ Booking Confirmed - SkillConnect #" + bookingId;
        String body = String.format(
            "Dear %s,\n\n" +
            "Your booking has been confirmed!\n\n" +
            "📋 Booking Details:\n" +
            "━━━━━━━━━━━━━━━━━━━━\n" +
            "Booking ID    : #%s\n" +
            "Worker Name   : %s\n" +
            "Skill         : %s\n" +
            "Date          : %s\n" +
            "Work Address  : %s\n" +
            "Advance Paid  : ₹%.2f\n\n" +
            "The worker will arrive at your location on the scheduled date.\n\n" +
            "For support, reply to this email.\n\n" +
            "Thank you for using SkillConnect! 🙏\n" +
            "Team SkillConnect - Connecting Rural Skills to City Needs",
            customerName, bookingId, workerName, skill, bookingDate, workAddress, advanceAmount
        );
        sendEmail(customerEmail, subject, body);
    }

    public void sendBookingNotificationToWorker(String workerEmail, String workerName,
                                                 String customerName, String customerPhone,
                                                 String bookingDate, String workAddress,
                                                 String workDescription, String bookingId) {
        String subject = "🔔 New Job Booking - SkillConnect #" + bookingId;
        String body = String.format(
            "Dear %s,\n\n" +
            "You have a new job booking!\n\n" +
            "📋 Job Details:\n" +
            "━━━━━━━━━━━━━━━━━━━━\n" +
            "Booking ID      : #%s\n" +
            "Customer Name   : %s\n" +
            "Customer Phone  : %s\n" +
            "Date            : %s\n" +
            "Work Address    : %s\n" +
            "Work Description: %s\n\n" +
            "Please be on time and carry all your tools.\n\n" +
            "Best wishes,\n" +
            "Team SkillConnect 🙏",
            workerName, bookingId, customerName, customerPhone,
            bookingDate, workAddress, workDescription
        );
        sendEmail(workerEmail, subject, body);
    }

    public void sendBookingReminderToWorker(String workerEmail, String workerName,
                                             String customerName, String customerPhone,
                                             String workAddress, String bookingId) {
        String subject = "⏰ Reminder: Job Tomorrow - SkillConnect #" + bookingId;
        String body = String.format(
            "Dear %s,\n\n" +
            "This is a reminder that you have a job scheduled for TOMORROW!\n\n" +
            "Customer    : %s\n" +
            "Phone       : %s\n" +
            "Address     : %s\n\n" +
            "Please be prepared and on time.\n\n" +
            "Team SkillConnect 🙏",
            workerName, customerName, customerPhone, workAddress
        );
        sendEmail(workerEmail, subject, body);
    }

    public void sendCancellationEmail(String email, String name, String bookingId, double refundAmount) {
        String subject = "❌ Booking Cancelled - SkillConnect #" + bookingId;
        String body = String.format(
            "Dear %s,\n\n" +
            "Your booking #%s has been cancelled.\n\n" +
            "Refund Amount : ₹%.2f\n" +
            "Refund will be credited to your original payment method within 5-7 business days.\n\n" +
            "We apologize for the inconvenience.\n\n" +
            "Team SkillConnect 🙏",
            name, bookingId, refundAmount
        );
        sendEmail(email, subject, body);
    }

    public void sendVerificationApprovedEmail(String workerEmail, String workerName) {
        String subject = "🎉 Profile Verified - You can now receive bookings!";
        String body = String.format(
            "Dear %s,\n\n" +
            "Congratulations! 🎉\n\n" +
            "Your SkillConnect profile has been verified by our admin team.\n" +
            "You will now appear in customer searches and can receive job bookings.\n\n" +
            "Tips to get more bookings:\n" +
            "• Keep your profile updated\n" +
            "• Respond to customers quickly\n" +
            "• Deliver quality work to get good reviews\n\n" +
            "Best wishes,\n" +
            "Team SkillConnect 🙏",
            workerName
        );
        sendEmail(workerEmail, subject, body);
    }
}
