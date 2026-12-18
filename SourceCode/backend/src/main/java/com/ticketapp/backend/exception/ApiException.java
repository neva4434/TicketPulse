package com.ticketapp.backend.exception;

import org.springframework.http.HttpStatus;

/** Uygulamanın kendi hatalarının ortak atası. GlobalExceptionHandler bunları JSON'a çevirir. */
public abstract class ApiException extends RuntimeException {

    private final HttpStatus status;

    protected ApiException(HttpStatus status, String message) {
        super(message);
        this.status = status;
    }

    public HttpStatus getStatus() {
        return status;
    }
}
