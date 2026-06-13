package com.mediai.service;

import com.mediai.dto.ApiResponse;
import com.mediai.dto.DashboardStats;
import com.mediai.entity.Appointment.AppointmentStatus;
import com.mediai.entity.User;
import com.mediai.repository.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import java.time.LocalDate;

@Service
public class DashboardService {

    @Autowired private UserRepository userRepository;
    @Autowired private DoctorRepository doctorRepository;
    @Autowired private AppointmentRepository appointmentRepository;

    public ApiResponse<DashboardStats> getAdminStats() {
        DashboardStats stats = new DashboardStats();
        stats.setTotalPatients(userRepository.countByRole(User.Role.PATIENT));
        stats.setTotalDoctors(doctorRepository.count());
        stats.setTotalAppointments(appointmentRepository.count());
        stats.setTodayAppointments(appointmentRepository.countByAppointmentDate(LocalDate.now()));
        stats.setCompletedAppointments(appointmentRepository.countByStatus(AppointmentStatus.COMPLETED));
        stats.setCancelledAppointments(appointmentRepository.countByStatus(AppointmentStatus.CANCELLED));
        stats.setScheduledAppointments(appointmentRepository.countByStatus(AppointmentStatus.SCHEDULED));
        Double revenue = appointmentRepository.getTotalRevenue();
        stats.setTotalRevenue(revenue != null ? revenue : 0.0);
        return ApiResponse.success("Stats fetched", stats);
    }
}
