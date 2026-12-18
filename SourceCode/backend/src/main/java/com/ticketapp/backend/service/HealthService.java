package com.ticketapp.backend.service;

import org.springframework.stereotype.Service;

import com.ticketapp.backend.repository.DatabaseHealthRepository;

@Service
public class HealthService {

    private final DatabaseHealthRepository repository;

    public HealthService(DatabaseHealthRepository repository) {
        this.repository = repository;
    }

    public String currentDatabase() {
        return repository.currentDatabase();
    }
}
