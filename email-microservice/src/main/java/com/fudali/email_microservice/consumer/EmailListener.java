package com.fudali.email_microservice.consumer;

import com.fudali.email_microservice.config.RabbitMQConfig;
import com.fudali.email_microservice.dtos.EmailRequestDTO;
import com.fudali.email_microservice.services.EmailService;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.stereotype.Component;

@Component
public class EmailListener {
    private final EmailService emailService;

    public EmailListener(EmailService emailService) {
        this.emailService = emailService;
    }

    @RabbitListener(queues = RabbitMQConfig.FILA_EMAIL)
    public void receiveEmail(EmailRequestDTO emailRequest) {
        try {
            System.out.println(">>> Processando e-mail para: " + emailRequest.to());
            emailService.sendEmail(emailRequest.to(), emailRequest.subject(), emailRequest.body());
        } catch (Exception e) {
            System.err.println("X ERRO FATAL: Não foi possível enviar o e-mail para " + emailRequest.to());
            System.err.println("Motivo: " + e.getMessage());
        }

    }
}
