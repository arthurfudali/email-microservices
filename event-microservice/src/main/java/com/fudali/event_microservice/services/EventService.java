package com.fudali.event_microservice.services;


import com.fudali.event_microservice.dtos.EmailRequestDTO;
import com.fudali.event_microservice.dtos.EventRequestDTO;
import com.fudali.event_microservice.dtos.RegistrationResponse;
import com.fudali.event_microservice.entities.Event;
import com.fudali.event_microservice.entities.Subscription;
import com.fudali.event_microservice.producer.EmailProducer;
import com.fudali.event_microservice.repositories.EventRepository;
import com.fudali.event_microservice.repositories.SubscriptionRepository;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;

@Service
public class EventService {

    private final EventRepository eventRepository;
    private final SubscriptionRepository subscriptionRepository;
    private final EmailProducer emailProducer;

    public EventService(EventRepository eventRepository, SubscriptionRepository subscriptionRepository, EmailProducer emailProducer) {
        this.eventRepository = eventRepository;
        this.subscriptionRepository = subscriptionRepository;
        this.emailProducer = emailProducer;
    }


    public List<Event> getAllEvents() {
        return eventRepository.findAll();
    }

    public List<Event> getUpcomingEvents() {
        return eventRepository.findUpcomingEvents(LocalDateTime.now());
    }

    public Event createEvent(EventRequestDTO eventRequest) {
        Event newEvent = new Event(eventRequest);
        return eventRepository.save(newEvent);
    }

    private Boolean isEventFull(Event event) {
        return event.getRegisteredParticipants() >= event.getMaxParticipants();
    }

    public RegistrationResponse registerParticipant(String eventId, String participantEmail) {

        return eventRepository.findById(eventId) // Retorna um Optional<Event>
                .map(event -> {
                    // Se o evento existe, entramos aqui
                    if (isEventFull(event)) {
                        return new RegistrationResponse(false, "Evento lotado!", HttpStatus.BAD_REQUEST);
                    }

                    executeSubscription(event, participantEmail);

                    return new RegistrationResponse(true, "Inscrição confirmada!", HttpStatus.CREATED);
                })
                .orElse(new RegistrationResponse(false, "Evento não encontrado", HttpStatus.NOT_FOUND));
    }

    private void executeSubscription(Event event, String email) {
        subscriptionRepository.save(new Subscription(event, email));
        event.setRegisteredParticipants(event.getRegisteredParticipants() + 1);
        eventRepository.save(event);
        emailProducer.sendEmailMessage(new EmailRequestDTO(email, "Confirmação de inscrição", "Sua inscrição para o evento: " + event.getTitle() + " está confirmada!"));
    }
}
