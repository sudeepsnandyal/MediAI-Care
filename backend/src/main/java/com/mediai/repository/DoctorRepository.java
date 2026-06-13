package com.mediai.repository;

import com.mediai.entity.Doctor;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import java.util.List;
import java.util.Optional;

@Repository
public interface DoctorRepository extends JpaRepository<Doctor, Long> {
    Optional<Doctor> findByEmail(String email);
    boolean existsByEmail(String email);
    List<Doctor> findByIsActiveTrueAndIsApprovedTrue();
    List<Doctor> findBySpecializationIgnoreCaseAndIsActiveTrueAndIsApprovedTrue(String specialization);

    @Query("SELECT d FROM Doctor d WHERE d.isActive = true AND d.isApproved = true AND " +
           "(LOWER(d.name) LIKE LOWER(CONCAT('%', :keyword, '%')) OR " +
           "LOWER(d.specialization) LIKE LOWER(CONCAT('%', :keyword, '%')))")
    List<Doctor> searchDoctors(@Param("keyword") String keyword);

    @Query("SELECT d FROM Doctor d WHERE d.isActive = true AND d.isApproved = true ORDER BY d.rating DESC")
    List<Doctor> findTopRatedDoctors();

    long countByIsApprovedFalse();
}
