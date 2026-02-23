package com.fudali.event_microservice.producer;

import com.fudali.event_microservice.config.RabbitMQConfig;
import com.fudali.event_microservice.dtos.EmailRequestDTO;
import lombok.extern.slf4j.Slf4j;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.stereotype.Component;

@Slf4j
@Component
public class EmailProducer {


    private final RabbitTemplate rabbitTemplate;

    public EmailProducer(RabbitTemplate rabbitTemplate) {
        this.rabbitTemplate = rabbitTemplate;
    }

    public void sendEmailMessage(EmailRequestDTO request) {
        log.info("Encaminhando pedido de e-mail para a fila: {}", request.to());

        // Envia para a fila específica definida na config
        rabbitTemplate.convertAndSend(RabbitMQConfig.FILA_EMAIL, request);

        log.info("Mensagem enviada com sucesso para o RabbitMQ!");
    }
}
