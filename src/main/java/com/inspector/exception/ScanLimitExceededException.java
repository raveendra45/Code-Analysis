package com.inspector.exception;

import org.springframework.http.HttpStatus;

public class ScanLimitExceededException extends InspectorException {
    public ScanLimitExceededException(String message) {
        super(message, HttpStatus.PAYMENT_REQUIRED);
    }
}
