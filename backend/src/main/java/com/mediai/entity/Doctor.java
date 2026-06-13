package com.mediai.entity;

import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;
import java.util.List;

@Entity
@Table(name = "doctors")
@Data
@NoArgsConstructor
@AllArgsConstructor
public class Doctor {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private String name;

    @Column(unique = true, nullable = false)
    private String email;

    @Column(nullable = false)
    private String password;

    @Column(nullable = false)
    private String specialization;

    private String qualification;
    private String experience;
    private String phone;
    private String profileImage;
    private String bio;
    private String licenseNumber;

    @Column(columnDefinition = "DECIMAL(3,2) DEFAULT 4.5")
    private Double rating = 4.5;

    @Column(name = "total_reviews")
    private Integer totalReviews = 0;

    @Column(name = "consultation_fee")
    private Integer consultationFee = 500;

    @Column(columnDefinition = "BOOLEAN DEFAULT true")
    private Boolean isAvailable = true;

    @Column(columnDefinition = "BOOLEAN DEFAULT false")
    private Boolean isApproved = false;

    @Column(columnDefinition = "BOOLEAN DEFAULT true")
    private Boolean isActive = true;

    @ElementCollection
    @CollectionTable(
        name = "doctor_available_days",
        joinColumns = @JoinColumn(name = "doctor_id")
    )
    @Column(name = "day")
    private List<String> availableDays;

    @Column(name = "start_time")
    private String startTime = "09:00";

    @Column(name = "end_time")
    private String endTime = "17:00";

    @Column(name = "created_at", updatable = false)
    private LocalDateTime createdAt = LocalDateTime.now();

    @Column(name = "updated_at")
    private LocalDateTime updatedAt = LocalDateTime.now();

    @OneToMany(mappedBy = "doctor", cascade = CascadeType.ALL)
    @JsonIgnore
    private List<Appointment> appointments;

    @PreUpdate
    public void onUpdate() {
        this.updatedAt = LocalDateTime.now();
    }
}