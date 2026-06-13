package com.mediai.dto;
import lombok.*;
import java.time.LocalDate;

@Data @NoArgsConstructor @AllArgsConstructor
public class AppointmentRequest {
    private Long doctorId;
    private LocalDate appointmentDate;
    private String timeSlot;
    private String symptoms;
    private Boolean isOnline = false;
}
