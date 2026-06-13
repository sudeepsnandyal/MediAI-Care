package com.mediai.service;

import com.mediai.dto.*;
import com.mediai.entity.*;
import com.mediai.repository.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import java.util.List;

@Service
public class PrescriptionService {

    @Autowired private PrescriptionRepository prescriptionRepository;
    @Autowired private AppointmentRepository appointmentRepository;

    public ApiResponse<Prescription> createPrescription(PrescriptionRequest request) {
        Appointment appointment = appointmentRepository.findById(request.getAppointmentId())
            .orElseThrow(() -> new RuntimeException("Appointment not found"));

        Prescription prescription = new Prescription();
        prescription.setAppointment(appointment);
        prescription.setDiagnosis(request.getDiagnosis());
        prescription.setMedicines(request.getMedicines());
        prescription.setInstructions(request.getInstructions());
        prescription.setFollowUpDate(request.getFollowUpDate());
        prescription.setLabTests(request.getLabTests());
        prescription.setDietAdvice(request.getDietAdvice());

        appointment.setStatus(Appointment.AppointmentStatus.COMPLETED);
        appointmentRepository.save(appointment);

        return ApiResponse.success("Prescription created!", prescriptionRepository.save(prescription));
    }

    public ApiResponse<Prescription> updatePrescription(Long id, PrescriptionRequest request) {
        Prescription prescription = prescriptionRepository.findById(id)
            .orElseThrow(() -> new RuntimeException("Prescription not found"));

        if (request.getDiagnosis() != null) prescription.setDiagnosis(request.getDiagnosis());
        if (request.getMedicines() != null) prescription.setMedicines(request.getMedicines());
        if (request.getInstructions() != null) prescription.setInstructions(request.getInstructions());
        if (request.getFollowUpDate() != null) prescription.setFollowUpDate(request.getFollowUpDate());
        if (request.getLabTests() != null) prescription.setLabTests(request.getLabTests());
        if (request.getDietAdvice() != null) prescription.setDietAdvice(request.getDietAdvice());

        return ApiResponse.success("Prescription updated!", prescriptionRepository.save(prescription));
    }

    public ApiResponse<Prescription> getPrescriptionByAppointment(Long appointmentId) {
        return prescriptionRepository.findByAppointmentId(appointmentId)
            .map(p -> ApiResponse.success("Prescription fetched", p))
            .orElse(ApiResponse.error("No prescription found for this appointment"));
    }

    public ApiResponse<List<Prescription>> getPatientPrescriptions(Long patientId) {
        return ApiResponse.success("Prescriptions fetched",
            prescriptionRepository.findByAppointmentPatientIdOrderByCreatedAtDesc(patientId));
    }

    public ApiResponse<List<Prescription>> getDoctorPrescriptions(Long doctorId) {
        return ApiResponse.success("Prescriptions fetched",
            prescriptionRepository.findByAppointmentDoctorIdOrderByCreatedAtDesc(doctorId));
    }
}
