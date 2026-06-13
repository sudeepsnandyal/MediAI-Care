package com.mediai.controller;

import com.mediai.dto.*;
import com.mediai.entity.Appointment;
import com.mediai.service.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@RestController
@RequestMapping("/api/dashboard")
@CrossOrigin(origins = "*")
public class DashboardController {
    @Autowired private DashboardService dashboardService;
    @Autowired private AppointmentService appointmentService;
    @Autowired private DoctorService doctorService;

    @GetMapping("/stats")
    public ResponseEntity<ApiResponse<DashboardStats>> stats() { return ResponseEntity.ok(dashboardService.getAdminStats()); }

    @GetMapping("/today-appointments")
    public ResponseEntity<ApiResponse<List<Appointment>>> today() { return ResponseEntity.ok(appointmentService.getTodayAppointments()); }

    @GetMapping("/all-appointments")
    public ResponseEntity<ApiResponse<List<Appointment>>> all() { return ResponseEntity.ok(appointmentService.getAllAppointments()); }

    @GetMapping("/pending-doctors")
    public ResponseEntity<?> pending() { return ResponseEntity.ok(doctorService.getPendingDoctors()); }

    @PutMapping("/approve-doctor/{id}")
    public ResponseEntity<?> approve(@PathVariable Long id) { return ResponseEntity.ok(doctorService.approveDoctor(id)); }
}
