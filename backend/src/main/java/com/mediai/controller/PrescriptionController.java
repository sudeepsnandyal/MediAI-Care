package com.mediai.controller;

import com.mediai.dto.ApiResponse;
import com.mediai.dto.PrescriptionRequest;
import com.mediai.entity.Prescription;
import com.mediai.service.PrescriptionService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/prescriptions")
@CrossOrigin(origins = "*")
public class PrescriptionController {

    @Autowired
    private PrescriptionService prescriptionService;

    @PostMapping
    public ResponseEntity<ApiResponse<Prescription>> create(
            @RequestBody PrescriptionRequest request) {

        return ResponseEntity.ok(
                prescriptionService.createPrescription(request));
    }

    @PutMapping("/{id}")
    public ResponseEntity<ApiResponse<Prescription>> update(
            @PathVariable Long id,
            @RequestBody PrescriptionRequest request) {

        return ResponseEntity.ok(
                prescriptionService.updatePrescription(id, request));
    }

    @GetMapping("/appointment/{aptId}")
    public ResponseEntity<ApiResponse<Prescription>> getByAppointment(
            @PathVariable Long aptId) {

        return ResponseEntity.ok(
                prescriptionService.getPrescriptionByAppointment(aptId));
    }

    @GetMapping("/patient/{patientId}")
    public ResponseEntity<ApiResponse<List<Prescription>>> getPatientPrescriptions(
            @PathVariable Long patientId) {

        return ResponseEntity.ok(
                prescriptionService.getPatientPrescriptions(patientId));
    }

    // NEW API FOR DOCTOR DASHBOARD
    @GetMapping("/doctor/{doctorId}")
    public ResponseEntity<ApiResponse<List<Prescription>>> getDoctorPrescriptions(
            @PathVariable Long doctorId) {

        return ResponseEntity.ok(
                prescriptionService.getDoctorPrescriptions(doctorId));
    }
}