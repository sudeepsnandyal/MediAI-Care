package com.mediai.repository;

import com.mediai.entity.Appointment;
import com.mediai.entity.Appointment.AppointmentStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import java.time.LocalDate;
import java.util.List;

@Repository
public interface AppointmentRepository extends JpaRepository<Appointment, Long> {
    List<Appointment> findByPatientIdOrderByCreatedAtDesc(Long patientId);
    List<Appointment> findByDoctorIdOrderByAppointmentDateDesc(Long doctorId);
    List<Appointment> findByStatus(AppointmentStatus status);
    List<Appointment> findByAppointmentDate(LocalDate date);

    @Query("SELECT COUNT(a) FROM Appointment a WHERE a.doctor.id = :doctorId AND a.appointmentDate = :date AND a.timeSlot = :slot AND a.status != 'CANCELLED'")
    int countSlotBookings(@Param("doctorId") Long doctorId, @Param("date") LocalDate date, @Param("slot") String slot);

    long countByStatus(AppointmentStatus status);
    long countByAppointmentDate(LocalDate date);

    @Query("SELECT SUM(a.consultationFee) FROM Appointment a WHERE a.status = 'COMPLETED'")
    Double getTotalRevenue();

    @Query("SELECT a FROM Appointment a WHERE a.appointmentDate = :date AND a.status != 'CANCELLED' ORDER BY a.timeSlot")
    List<Appointment> findTodayAppointments(@Param("date") LocalDate date);
}
