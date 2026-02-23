package com.fudali.event_microservice.dtos;

import org.springframework.http.HttpStatus;

public record RegistrationResponse(
        boolean success,
        String message,
        HttpStatus status
) {
}