package com.mediai.repository;

import com.mediai.entity.Prescription;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.List;
import java.util.Optional;

@Repository
public interface PrescriptionRepository extends JpaRepository<Prescription, Long> {
    Optional<Prescription> findByAppointmentId(Long appointmentId);
    List<Prescription> findByAppointmentPatientIdOrderByCreatedAtDesc(Long patientId);
    List<Prescription> findByAppointmentDoctorIdOrderByCreatedAtDesc(Long doctorId);
}
