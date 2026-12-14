package com.ticketapp.backend.event;

import java.util.List;

import org.springframework.stereotype.Service;

@Service
public class EventService {

    private final EventRepository repository;

    public EventService(EventRepository repository) {
        this.repository = repository;
    }

    public List<EventResponse> listEvents() {
return repository.findAllByArchivedFalseOrderByStartsAtAscIdAsc()                .stream()
                .map(Event::toResponse)
                .toList();
    }
}