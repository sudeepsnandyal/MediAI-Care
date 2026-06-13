package com.mediai.dto;

import com.mediai.entity.Prescription;
import lombok.*;
import java.time.LocalDate;
import java.util.List;

@Data @NoArgsConstructor @AllArgsConstructor
public class PrescriptionRequest {
    private Long appointmentId;
    private String diagnosis;
    private List<Prescription.Medicine> medicines;
    private String instructions;
    private LocalDate followUpDate;
    private String labTests;
    private String dietAdvice;
}
