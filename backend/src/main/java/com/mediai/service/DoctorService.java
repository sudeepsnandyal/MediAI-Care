package com.mediai.service;

import com.mediai.dto.ApiResponse;
import com.mediai.entity.Doctor;
import com.mediai.repository.DoctorRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import java.util.List;

@Service
public class DoctorService {

    @Autowired private DoctorRepository doctorRepository;

    public ApiResponse<List<Doctor>> getAllDoctors() {
        List<Doctor> doctors = doctorRepository.findByIsActiveTrueAndIsApprovedTrue();
        return ApiResponse.success("Doctors fetched", doctors);
    }

    public ApiResponse<Doctor> getDoctorById(Long id) {
        Doctor doctor = doctorRepository.findById(id)
            .orElseThrow(() -> new RuntimeException("Doctor not found"));
        return ApiResponse.success("Doctor fetched", doctor);
    }

    public ApiResponse<List<Doctor>> getDoctorsBySpecialization(String specialization) {
        return ApiResponse.success("Doctors fetched",
            doctorRepository.findBySpecializationIgnoreCaseAndIsActiveTrueAndIsApprovedTrue(specialization));
    }

    public ApiResponse<List<Doctor>> searchDoctors(String keyword) {
        return ApiResponse.success("Search results", doctorRepository.searchDoctors(keyword));
    }

    public ApiResponse<List<Doctor>> getTopRatedDoctors() {
        return ApiResponse.success("Top doctors", doctorRepository.findTopRatedDoctors());
    }

    public ApiResponse<Doctor> updateDoctor(Long id, Doctor updated) {
        Doctor doctor = doctorRepository.findById(id)
            .orElseThrow(() -> new RuntimeException("Doctor not found"));
        if (updated.getBio() != null) doctor.setBio(updated.getBio());
        if (updated.getConsultationFee() != null) doctor.setConsultationFee(updated.getConsultationFee());
        if (updated.getAvailableDays() != null) doctor.setAvailableDays(updated.getAvailableDays());
        if (updated.getStartTime() != null) doctor.setStartTime(updated.getStartTime());
        if (updated.getEndTime() != null) doctor.setEndTime(updated.getEndTime());
        if (updated.getIsAvailable() != null) doctor.setIsAvailable(updated.getIsAvailable());
        return ApiResponse.success("Doctor updated", doctorRepository.save(doctor));
    }

    public ApiResponse<List<Doctor>> getPendingDoctors() {
        List<Doctor> all = doctorRepository.findAll();
        all.removeIf(d -> d.getIsApproved() || !d.getIsActive());
        return ApiResponse.success("Pending doctors", all);
    }

    public ApiResponse<Doctor> approveDoctor(Long id) {
        Doctor doctor = doctorRepository.findById(id)
            .orElseThrow(() -> new RuntimeException("Doctor not found"));
        doctor.setIsApproved(true);
        return ApiResponse.success("Doctor approved", doctorRepository.save(doctor));
    }
}
