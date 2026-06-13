package com.mediai.entity;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import java.time.LocalDateTime;

@Entity
@Table(name = "chatbot_history")
@Data
@NoArgsConstructor
@AllArgsConstructor
public class ChatbotHistory {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id")
    private User user;

    @Column(columnDefinition = "TEXT", nullable = false)
    private String message;

    @Column(columnDefinition = "TEXT")
    private String response;

    @Enumerated(EnumType.STRING)
    private MessageType messageType = MessageType.GENERAL;

    @Column(nullable = false)
    private LocalDateTime timestamp = LocalDateTime.now();

    public enum MessageType {
        GENERAL, SYMPTOM_CHECK, MEDICINE_INFO, APPOINTMENT, EMERGENCY
    }
}
