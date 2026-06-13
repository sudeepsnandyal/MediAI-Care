package com.mediai.controller;

import com.mediai.dto.ApiResponse;
import com.mediai.dto.AppointmentRequest;
import com.mediai.entity.Appointment;
import com.mediai.service.AppointmentService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.security.Principal;
import java.util.List;

@RestController
@RequestMapping("/api/appointments")
@CrossOrigin(origins = "*")
public class AppointmentController {

    @Autowired
    private AppointmentService appointmentService;

    @PostMapping
    public ResponseEntity<ApiResponse<Appointment>> bookAppointment(
            Principal principal,
            @RequestBody AppointmentRequest request) {

        return ResponseEntity.ok(
                appointmentService.bookAppointment(
                        principal.getName(),
                        request));
    }

    @GetMapping
    public ResponseEntity<ApiResponse<List<Appointment>>> getPatientAppointments(
            Principal principal) {

        return ResponseEntity.ok(
                appointmentService.getPatientAppointments(
                        principal.getName()));
    }

    // NEW API FOR DOCTOR DASHBOARD
    @GetMapping("/doctor/{email}")
    public ResponseEntity<ApiResponse<List<Appointment>>> getDoctorAppointments(
            @PathVariable String email) {

        return ResponseEntity.ok(
                appointmentService.getDoctorAppointments(email));
    }

    @GetMapping("/{id}")
    public ResponseEntity<ApiResponse<Appointment>> getAppointmentById(
            @PathVariable Long id) {

        return ResponseEntity.ok(
                appointmentService.getAppointmentById(id));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<ApiResponse<Appointment>> cancelAppointment(
            @PathVariable Long id,
            Principal principal) {

        return ResponseEntity.ok(
                appointmentService.cancelAppointment(
                        id,
                        principal.getName()));
    }

    @PutMapping("/{id}/confirm")
    public ResponseEntity<ApiResponse<Appointment>> confirmAppointment(
            @PathVariable Long id) {

        return ResponseEntity.ok(
                appointmentService.confirmAppointment(id));
    }

    @PutMapping("/{id}/complete")
    public ResponseEntity<ApiResponse<Appointment>> completeAppointment(
            @PathVariable Long id) {

        return ResponseEntity.ok(
                appointmentService.completeAppointment(id));
    }
}