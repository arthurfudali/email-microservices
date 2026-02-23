package com.fudali.email_microservice.controllers;

import com.fudali.email_microservice.dtos.EmailRequestDTO;
import com.fudali.email_microservice.services.EmailService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/email")
public class EmailController {

    private final EmailService emailService;

    public EmailController(EmailService emailService) {
        this.emailService = emailService;
    }

    @PostMapping("/send")
    public ResponseEntity<String> sendEmail(@RequestBody EmailRequestDTO emailRequestDTO) {
        try {
            emailService.sendEmail(emailRequestDTO.to(), emailRequestDTO.subject(), emailRequestDTO.body());
            return ResponseEntity.ok().body("Email sent successfully");
        } catch (Exception e) {
            return ResponseEntity.internalServerError().body("Email sent failed: " + e.getMessage());
        }
    }
}
