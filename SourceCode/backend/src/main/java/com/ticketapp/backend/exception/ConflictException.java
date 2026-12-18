package com.ticketapp.backend.exception;

import org.springframework.http.HttpStatus;

/** İstek mevcut durumla çakışıyor, örn. stok yetersiz (409). */
public class ConflictException extends ApiException {

    public ConflictException(String message) {
        super(HttpStatus.CONFLICT, message);
    }
}
