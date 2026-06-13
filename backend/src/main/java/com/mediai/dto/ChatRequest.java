package com.mediai.dto;
import lombok.*;

@Data @NoArgsConstructor @AllArgsConstructor
public class ChatRequest {
    private String message;
    private String context;
}
