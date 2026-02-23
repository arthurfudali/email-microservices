package com.fudali.email_microservice.dtos;


public record EmailRequestDTO(String to, String subject, String body) {

}
