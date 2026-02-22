package com.skillconnect.service;

import com.skillconnect.dto.DashboardDto;
import com.skillconnect.enums.BookingStatus;
import com.skillconnect.enums.Role;
import com.skillconnect.repository.BookingRepository;
import com.skillconnect.repository.UserRepository;
import com.skillconnect.repository.WorkerProfileRepository;
import org.springframework.stereotype.Service;

@Service
public class AdminService {

    private final UserRepository userRepository;
    private final WorkerProfileRepository workerProfileRepository;
    private final BookingRepository bookingRepository;

    public AdminService(UserRepository userRepository, WorkerProfileRepository workerProfileRepository,
                        BookingRepository bookingRepository) {
        this.userRepository = userRepository;
        this.workerProfileRepository = workerProfileRepository;
        this.bookingRepository = bookingRepository;
    }

    public DashboardDto getDashboard() {
        DashboardDto dto = new DashboardDto();
        dto.setTotalWorkers(userRepository.findByRole(Role.WORKER).size());
        dto.setVerifiedWorkers(workerProfileRepository.countByIsVerifiedTrue());
        dto.setTotalCustomers(userRepository.findByRole(Role.CUSTOMER).size());
        dto.setTotalBookings(bookingRepository.count());
        dto.setPendingBookings(bookingRepository.countByStatus(BookingStatus.PENDING));
        dto.setCompletedBookings(bookingRepository.countByStatus(BookingStatus.COMPLETED));
        dto.setPendingVerifications(workerProfileRepository.findByIsVerifiedFalse().size());
        return dto;
    }
}
