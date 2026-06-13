package com.mediai;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.scheduling.annotation.EnableScheduling;

@SpringBootApplication
@EnableScheduling
public class MediAiCareApplication {
    public static void main(String[] args) {
        SpringApplication.run(MediAiCareApplication.class, args);
        System.out.println("\n===================================");
        System.out.println("   MediAI Care is RUNNING!");
        System.out.println("   http://localhost:8080");
        System.out.println("   Swagger: http://localhost:8080/swagger-ui.html");
        System.out.println("===================================\n");
    }
}
