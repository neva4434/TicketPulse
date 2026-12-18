package com.ticketapp.backend.exception;

import org.springframework.http.HttpStatus;

/** Aranan kayıt bulunamadı (404). */
public class ResourceNotFoundException extends ApiException {

    public ResourceNotFoundException(String message) {
        super(HttpStatus.NOT_FOUND, message);
    }
}
