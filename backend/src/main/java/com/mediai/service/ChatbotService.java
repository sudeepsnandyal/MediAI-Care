package com.mediai.service;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.mediai.dto.ApiResponse;
import com.mediai.entity.ChatbotHistory;
import com.mediai.entity.User;
import com.mediai.repository.ChatbotHistoryRepository;
import com.mediai.repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.util.List;

@Service
public class ChatbotService {

    @Autowired private ChatbotHistoryRepository chatbotHistoryRepository;
    @Autowired private UserRepository userRepository;

    @Value("${openai.api.key:demo}")
    private String openAiApiKey;

    @Value("${openai.api.url:https://api.openai.com/v1/chat/completions}")
    private String openAiUrl;

    @Value("${openai.model:gpt-3.5-turbo}")
    private String model;

    private static final String SYSTEM_PROMPT = """
        You are MediAI - an intelligent health assistant for MediAI Care platform.
        You help patients with:
        - Symptom checking and health advice
        - Medicine information (dosage, side effects, interactions)
        - Appointment booking guidance
        - Health FAQs (diabetes, BP, fever, diet)
        - Doctor specialization recommendations
        Always:
        - Be empathetic and professional
        - Recommend consulting a doctor for serious symptoms
        - Provide clear, simple explanations
        - For emergencies, always say call 911 or emergency services
        - Never diagnose definitively, always recommend professional consultation
        """;

    public ApiResponse<String> chat(String userMessage, String userEmail) {
        String response;
        ChatbotHistory.MessageType messageType = classifyMessage(userMessage);

        // Try OpenAI API first; fallback to rule-based
        if (!openAiApiKey.equals("demo") && !openAiApiKey.equals("YOUR_OPENAI_API_KEY_HERE")) {
            response = callOpenAI(userMessage);
        } else {
            response = getRuleBasedResponse(userMessage);
        }

        // Save history
        if (userEmail != null) {
            userRepository.findByEmail(userEmail).ifPresent(user -> {
                ChatbotHistory history = new ChatbotHistory();
                history.setUser(user);
                history.setMessage(userMessage);
                history.setResponse(response);
                history.setMessageType(messageType);
                chatbotHistoryRepository.save(history);
            });
        }

        return ApiResponse.success("Response generated", response);
    }

    private String callOpenAI(String userMessage) {
        try {
            String requestBody = """
                {
                    "model": "%s",
                    "messages": [
                        {"role": "system", "content": "%s"},
                        {"role": "user", "content": "%s"}
                    ],
                    "max_tokens": 500,
                    "temperature": 0.7
                }
                """.formatted(model,
                    SYSTEM_PROMPT.replace("\"", "\\\"").replace("\n", "\\n"),
                    userMessage.replace("\"", "\\\""));

            HttpClient client = HttpClient.newHttpClient();
            HttpRequest request = HttpRequest.newBuilder()
                .uri(URI.create(openAiUrl))
                .header("Content-Type", "application/json")
                .header("Authorization", "Bearer " + openAiApiKey)
                .POST(HttpRequest.BodyPublishers.ofString(requestBody))
                .build();

            HttpResponse<String> response = client.send(request, HttpResponse.BodyHandlers.ofString());

            ObjectMapper mapper = new ObjectMapper();
            JsonNode root = mapper.readTree(response.body());
            return root.path("choices").get(0).path("message").path("content").asText();

        } catch (Exception e) {
            return getRuleBasedResponse(userMessage);
        }
    }

    private String getRuleBasedResponse(String message) {
        String lower = message.toLowerCase();

        if (lower.contains("headache") && lower.contains("fever")) {
            return "🌡️ **Headache + Fever Analysis:**\n\n" +
                "**Possible Causes:**\n• Viral infection (flu, cold)\n• Dengue or Malaria (if recent travel)\n• Typhoid\n• COVID-19\n\n" +
                "**Immediate Steps:**\n✅ Rest and stay hydrated\n✅ Take paracetamol (as directed)\n✅ Monitor temperature\n✅ Avoid self-medication with antibiotics\n\n" +
                "⚠️ **See a doctor if:**\n• Fever > 103°F (39.4°C)\n• Symptoms last more than 3 days\n• Severe headache or neck stiffness\n\n" +
                "💡 Would you like to book an appointment with a General Physician?";
        }

        if (lower.contains("paracetamol") || lower.contains("panadol")) {
            return "💊 **Paracetamol Information:**\n\n" +
                "**Standard Dosage:**\n• Adults: 500mg-1000mg every 4-6 hours\n• Maximum: 4g (4000mg) per day\n• Children: Based on weight (consult pediatrician)\n\n" +
                "**Take with:**\n✅ Water\n✅ Food (optional, reduces stomach upset)\n\n" +
                "**Side Effects:**\n• Rare at normal doses\n• Overdose can cause liver damage\n\n" +
                "⚠️ Avoid alcohol while taking paracetamol.\n\n" +
                "Do you have any other medicine questions?";
        }

        if (lower.contains("metformin")) {
            return "💊 **Metformin Information:**\n\n" +
                "**Used for:** Type 2 Diabetes management\n\n" +
                "**How to take:**\n✅ Take with meals to reduce stomach upset\n✅ Swallow whole, don't crush\n✅ Take at same time each day\n\n" +
                "**Common Side Effects:**\n• Nausea, vomiting (usually temporary)\n• Diarrhea\n• Stomach upset\n\n" +
                "**Important:**\n⚠️ Never stop without doctor's advice\n⚠️ Monitor blood sugar regularly\n\n" +
                "💡 Regular check-ups are essential while on Metformin.";
        }

        if (lower.contains("chest pain") || lower.contains("heart attack")) {
            return "🚨 **EMERGENCY ALERT!**\n\n" +
                "Chest pain can be a sign of a serious heart condition.\n\n" +
                "**CALL 112 or 911 IMMEDIATELY**\n\n" +
                "While waiting for help:\n✅ Sit or lie down comfortably\n✅ Loosen tight clothing\n✅ Stay calm and breathe slowly\n✅ Do NOT eat or drink anything\n\n" +
                "⚠️ Do NOT ignore chest pain. It requires immediate medical attention.";
        }

        if (lower.contains("diabetes") || lower.contains("sugar")) {
            return "🩺 **Diabetes Information:**\n\n" +
                "**Types:**\n• Type 1: Immune system attacks insulin-producing cells\n• Type 2: Body doesn't use insulin effectively\n• Gestational: During pregnancy\n\n" +
                "**Management:**\n✅ Regular blood sugar monitoring\n✅ Healthy diet (low sugar, high fiber)\n✅ Regular exercise (30 min/day)\n✅ Medication as prescribed\n✅ Regular doctor checkups\n\n" +
                "**Warning Signs:**\n• Frequent urination\n• Excessive thirst\n• Blurry vision\n• Slow healing wounds\n\n" +
                "💡 Would you like to see our Endocrinologist specialists?";
        }

        if (lower.contains("blood pressure") || lower.contains("bp") || lower.contains("hypertension")) {
            return "❤️ **Blood Pressure Guide:**\n\n" +
                "**Normal Range:** 120/80 mmHg\n**High BP:** Above 140/90 mmHg\n**Low BP:** Below 90/60 mmHg\n\n" +
                "**Control High BP:**\n✅ Reduce salt intake\n✅ Exercise regularly\n✅ Lose excess weight\n✅ Limit alcohol\n✅ Quit smoking\n✅ Take medications as prescribed\n\n" +
                "**Symptoms to Watch:**\n• Severe headache\n• Chest pain\n• Dizziness\n• Blurred vision\n\n" +
                "💡 Regular monitoring is key! Book a Cardiologist appointment?";
        }

        if (lower.contains("appointment") || lower.contains("book") || lower.contains("doctor")) {
            return "📅 **Booking an Appointment:**\n\n" +
                "Here's how to book on MediAI Care:\n\n" +
                "1️⃣ Browse our **Doctors section**\n" +
                "2️⃣ Filter by **specialization, rating, or availability**\n" +
                "3️⃣ Click **Book Appointment**\n" +
                "4️⃣ Choose **date and time slot**\n" +
                "5️⃣ Describe your **symptoms**\n" +
                "6️⃣ **Confirm** booking\n\n" +
                "Available Specializations:\n🔹 General Physician\n🔹 Cardiologist\n🔹 Dermatologist\n🔹 Pediatrician\n🔹 Orthopedic\n🔹 Neurologist\n🔹 Gynecologist\n\n" +
                "Would you like me to help you find the right specialist?";
        }

        if (lower.contains("hello") || lower.contains("hi") || lower.contains("hey")) {
            return "👋 **Hello! Welcome to MediAI Care!**\n\n" +
                "I'm your AI Health Assistant. I can help you with:\n\n" +
                "🩺 **Symptom Checking** - Describe your symptoms\n" +
                "💊 **Medicine Info** - Dosage, side effects, interactions\n" +
                "📅 **Appointments** - Book or manage appointments\n" +
                "❓ **Health FAQs** - Diabetes, BP, fever, diet advice\n" +
                "👨‍⚕️ **Find Specialists** - Right doctor for your needs\n\n" +
                "How can I assist you today?";
        }

        if (lower.contains("fever")) {
            return "🌡️ **Fever Management:**\n\n" +
                "**Low-grade fever (99-100.4°F):**\n✅ Rest at home\n✅ Stay hydrated\n✅ Light clothing\n\n" +
                "**Moderate fever (100.4-103°F):**\n✅ Paracetamol as directed\n✅ Cool compress on forehead\n✅ Plenty of fluids\n\n" +
                "**High fever (103°F+):**\n⚠️ Seek immediate medical care\n\n" +
                "**See a doctor if:**\n• Fever lasts more than 3 days\n• Accompanied by severe headache\n• Rash appears\n• Difficulty breathing";
        }

        if (lower.contains("diet") || lower.contains("nutrition") || lower.contains("food")) {
            return "🥗 **Healthy Diet Tips:**\n\n" +
                "**Eat More:**\n✅ Fruits and vegetables (5 servings/day)\n✅ Whole grains\n✅ Lean proteins\n✅ Healthy fats (nuts, olive oil)\n✅ Water (8 glasses/day)\n\n" +
                "**Reduce:**\n❌ Processed foods\n❌ Sugar and sugary drinks\n❌ Saturated fats\n❌ Excess salt\n❌ Alcohol\n\n" +
                "💡 A balanced diet is the foundation of good health. Consult a nutritionist for personalized advice!";
        }

        return "🤖 **MediAI Care Assistant:**\n\n" +
            "I understand you're asking about: *\"" + message + "\"*\n\n" +
            "I can help you with:\n" +
            "• 🩺 Symptom analysis (e.g., 'I have headache and fever')\n" +
            "• 💊 Medicine queries (e.g., 'How to take paracetamol?')\n" +
            "• 📅 Appointment booking guidance\n" +
            "• ❤️ Chronic disease info (diabetes, BP, heart)\n" +
            "• 🥗 Diet and wellness tips\n\n" +
            "Please describe your health concern and I'll assist you better!\n\n" +
            "⚠️ *For medical emergencies, please call 112 immediately.*";
    }

    private ChatbotHistory.MessageType classifyMessage(String message) {
        String lower = message.toLowerCase();
        if (lower.contains("emergency") || lower.contains("chest pain") || lower.contains("911")) return ChatbotHistory.MessageType.EMERGENCY;
        if (lower.contains("appointment") || lower.contains("book") || lower.contains("doctor")) return ChatbotHistory.MessageType.APPOINTMENT;
        if (lower.contains("medicine") || lower.contains("tablet") || lower.contains("dosage") || lower.contains("drug")) return ChatbotHistory.MessageType.MEDICINE_INFO;
        if (lower.contains("symptom") || lower.contains("pain") || lower.contains("fever") || lower.contains("headache")) return ChatbotHistory.MessageType.SYMPTOM_CHECK;
        return ChatbotHistory.MessageType.GENERAL;
    }

    public ApiResponse<List<ChatbotHistory>> getChatHistory(String email) {
        User user = userRepository.findByEmail(email).orElseThrow(() -> new RuntimeException("User not found"));
        return ApiResponse.success("History fetched", chatbotHistoryRepository.findByUserIdOrderByTimestampDesc(user.getId()));
    }
}
