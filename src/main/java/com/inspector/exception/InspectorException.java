package com.inspector.exception;

import org.springframework.http.HttpStatus;

/** Base exception for all business logic exceptions in the Inspector platform. */
public class InspectorException extends RuntimeException {
    
    private final HttpStatus status;

    public InspectorException(String message) {
        super(message);
        this.status = HttpStatus.BAD_REQUEST;
    }

    public InspectorException(String message, HttpStatus status) {
        super(message);
        this.status = status;
    }

    public InspectorException(String message, Throwable cause, HttpStatus status) {
        super(message, cause);
        this.status = status;
    }

    public HttpStatus getStatus() {
        return status;
    }
}
