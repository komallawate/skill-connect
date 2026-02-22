package com.skillconnect.dto;

import lombok.Data;

@Data
public class DashboardDto {
    private long totalWorkers;
    private long verifiedWorkers;
    private long totalCustomers;
    private long totalBookings;
    private long pendingBookings;
    private long completedBookings;
    private long pendingVerifications;
}
