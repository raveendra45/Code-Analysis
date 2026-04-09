package com.inspector.exception;

import org.springframework.http.HttpStatus;

public class InvalidProjectException extends InspectorException {
    public InvalidProjectException(String message) {
        super(message, HttpStatus.UNPROCESSABLE_ENTITY);
    }
}
