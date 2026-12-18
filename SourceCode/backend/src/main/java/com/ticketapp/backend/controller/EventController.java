package com.ticketapp.backend.controller;

import java.util.List;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

import com.ticketapp.backend.dto.EventResponse;
import com.ticketapp.backend.service.EventService;

@RestController
public class EventController {

    private final EventService eventService;

    public EventController(EventService eventService) {
        this.eventService = eventService;
    }

    @GetMapping("/api/events")
    public List<EventResponse> listEvents() {
        return eventService.listEvents();
    }
}
