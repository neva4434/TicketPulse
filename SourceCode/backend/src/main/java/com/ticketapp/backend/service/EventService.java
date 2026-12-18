package com.ticketapp.backend.service;

import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.ticketapp.backend.dto.EventResponse;
import com.ticketapp.backend.repository.EventRepository;

@Service
public class EventService {

    private final EventRepository repository;

    public EventService(EventRepository repository) {
        this.repository = repository;
    }

    @Transactional(readOnly = true)
    public List<EventResponse> listEvents() {
        return repository.findAllByArchivedFalseOrderByStartsAtAscIdAsc()
                .stream()
                .map(EventResponse::from)
                .toList();
    }
}
