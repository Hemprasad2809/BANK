package com.amex.ar.exception;

/**
 * Exception thrown when a payment request is invalid (e.g., amount is zero or negative).
 */
public class InvalidPaymentException extends RuntimeException {
    public InvalidPaymentException(String message) {
        super(message);
    }
}
