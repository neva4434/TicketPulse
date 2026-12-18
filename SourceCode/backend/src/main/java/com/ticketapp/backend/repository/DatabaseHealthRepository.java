package com.ticketapp.backend.repository;

import org.springframework.stereotype.Repository;

import jakarta.persistence.EntityManager;

@Repository
public class DatabaseHealthRepository {

    private final EntityManager entityManager;

    public DatabaseHealthRepository(EntityManager entityManager) {
        this.entityManager = entityManager;
    }

    public String currentDatabase() {
        return (String) entityManager
                .createNativeQuery("SELECT current_database()")
                .getSingleResult();
    }
}
