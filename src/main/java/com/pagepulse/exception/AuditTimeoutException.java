package com.pagepulse.exception;

public class AuditTimeoutException extends RuntimeException {
    public AuditTimeoutException(String message) {
        super(message);
    }
}
