package com.fudali.event_microservice.controllers;

import com.fudali.event_microservice.dtos.EventRequestDTO;
import com.fudali.event_microservice.dtos.RegistrationResponse;
import com.fudali.event_microservice.dtos.SubscriptionRequestDTO;
import com.fudali.event_microservice.entities.Event;
import com.fudali.event_microservice.services.EventService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;


@RestController
@RequestMapping("/events")
public class EventController {

    private final EventService eventService;

    public EventController(EventService eventService) {
        this.eventService = eventService;
    }

    @GetMapping
    public List<Event> getAllEvents() {
        return eventService.getAllEvents();
    }

    @GetMapping("/upcoming")
    public List<Event> getUpcomingEvents() {
        return eventService.getUpcomingEvents();
    }

    @PostMapping
    public Event createEvent(@RequestBody EventRequestDTO event) {
        return eventService.createEvent(event);
    }

    @PostMapping("/{eventId}/register")
    public ResponseEntity<RegistrationResponse> registerParticipant(@PathVariable String eventId, @RequestBody SubscriptionRequestDTO subscriptionRequest) {
        RegistrationResponse response = eventService.registerParticipant(eventId, subscriptionRequest.participantEmail());
        return ResponseEntity.status(response.status()).body(response);
    }
}
