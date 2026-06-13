package com.mediai.controller;

import com.mediai.dto.*;
import com.mediai.entity.ChatbotHistory;
import com.mediai.service.ChatbotService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@RestController
@RequestMapping("/api/chatbot")
@CrossOrigin(origins = "*")
public class ChatbotController {
    @Autowired private ChatbotService chatbotService;

    @PostMapping("/message")
    public ResponseEntity<ApiResponse<String>> send(@RequestBody ChatRequest req, @AuthenticationPrincipal UserDetails ud) {
        String email = ud != null ? ud.getUsername() : null;
        return ResponseEntity.ok(chatbotService.chat(req.getMessage(), email));
    }

    @GetMapping("/history")
    public ResponseEntity<ApiResponse<List<ChatbotHistory>>> history(@AuthenticationPrincipal UserDetails ud) {
        return ResponseEntity.ok(chatbotService.getChatHistory(ud.getUsername()));
    }
}
