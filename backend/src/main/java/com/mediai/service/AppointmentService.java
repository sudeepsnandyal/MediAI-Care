package com.mediai.service;

import com.mediai.dto.*;
import com.mediai.entity.*;
import com.mediai.entity.Appointment.AppointmentStatus;
import com.mediai.repository.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import java.time.LocalDate;
import java.util.List;

@Service
public class AppointmentService {

    @Autowired private AppointmentRepository appointmentRepository;
    @Autowired private UserRepository userRepository;
    @Autowired private DoctorRepository doctorRepository;

    public ApiResponse<Appointment> bookAppointment(String patientEmail, AppointmentRequest request) {
        User patient = userRepository.findByEmail(patientEmail)
            .orElseThrow(() -> new RuntimeException("Patient not found"));
        Doctor doctor = doctorRepository.findById(request.getDoctorId())
            .orElseThrow(() -> new RuntimeException("Doctor not found"));

        if (!doctor.getIsAvailable()) {
            return ApiResponse.error("Doctor is not available.");
        }

        // Check slot availability
        int slotBookings = appointmentRepository.countSlotBookings(
            doctor.getId(), request.getAppointmentDate(), request.getTimeSlot());
        if (slotBookings > 0) {
            return ApiResponse.error("This time slot is already booked. Please choose another.");
        }

        Appointment appointment = new Appointment();
        appointment.setPatient(patient);
        appointment.setDoctor(doctor);
        appointment.setAppointmentDate(request.getAppointmentDate());
        appointment.setTimeSlot(request.getTimeSlot());
        appointment.setSymptoms(request.getSymptoms());
        appointment.setStatus(AppointmentStatus.SCHEDULED);
        appointment.setConsultationFee(doctor.getConsultationFee());
        appointment.setIsOnline(request.getIsOnline() != null ? request.getIsOnline() : false);

        return ApiResponse.success("Appointment booked successfully!", appointmentRepository.save(appointment));
    }

    public ApiResponse<List<Appointment>> getPatientAppointments(String email) {
        User patient = userRepository.findByEmail(email)
            .orElseThrow(() -> new RuntimeException("Patient not found"));
        return ApiResponse.success("Appointments fetched",
            appointmentRepository.findByPatientIdOrderByCreatedAtDesc(patient.getId()));
    }

    public ApiResponse<List<Appointment>> getDoctorAppointments(String email) {
        Doctor doctor = doctorRepository.findByEmail(email)
            .orElseThrow(() -> new RuntimeException("Doctor not found"));
        return ApiResponse.success("Appointments fetched",
            appointmentRepository.findByDoctorIdOrderByAppointmentDateDesc(doctor.getId()));
    }

    public ApiResponse<Appointment> getAppointmentById(Long id) {
        Appointment apt = appointmentRepository.findById(id)
            .orElseThrow(() -> new RuntimeException("Appointment not found"));
        return ApiResponse.success("Appointment fetched", apt);
    }

    public ApiResponse<Appointment> cancelAppointment(Long id, String email) {
        Appointment apt = appointmentRepository.findById(id)
            .orElseThrow(() -> new RuntimeException("Appointment not found"));
        if (apt.getStatus() == AppointmentStatus.COMPLETED) {
            return ApiResponse.error("Cannot cancel a completed appointment.");
        }
        apt.setStatus(AppointmentStatus.CANCELLED);
        return ApiResponse.success("Appointment cancelled.", appointmentRepository.save(apt));
    }

    public ApiResponse<Appointment> confirmAppointment(Long id) {
        Appointment apt = appointmentRepository.findById(id)
            .orElseThrow(() -> new RuntimeException("Appointment not found"));
        apt.setStatus(AppointmentStatus.CONFIRMED);
        return ApiResponse.success("Appointment confirmed.", appointmentRepository.save(apt));
    }

    public ApiResponse<Appointment> completeAppointment(Long id) {
        Appointment apt = appointmentRepository.findById(id)
            .orElseThrow(() -> new RuntimeException("Appointment not found"));
        apt.setStatus(AppointmentStatus.COMPLETED);
        return ApiResponse.success("Appointment completed.", appointmentRepository.save(apt));
    }

    public ApiResponse<List<Appointment>> getAllAppointments() {
        return ApiResponse.success("All appointments", appointmentRepository.findAll());
    }

    public ApiResponse<List<Appointment>> getTodayAppointments() {
        return ApiResponse.success("Today's appointments",
            appointmentRepository.findTodayAppointments(LocalDate.now()));
    }
}
