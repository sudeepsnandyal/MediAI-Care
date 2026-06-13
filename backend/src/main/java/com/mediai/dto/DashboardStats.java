package com.mediai.dto;
import lombok.*;

@Data @NoArgsConstructor @AllArgsConstructor
public class DashboardStats {
    private long totalPatients;
    private long totalDoctors;
    private long totalAppointments;
    private long todayAppointments;
    private long completedAppointments;
    private long cancelledAppointments;
    private long scheduledAppointments;
    private double totalRevenue;
}
