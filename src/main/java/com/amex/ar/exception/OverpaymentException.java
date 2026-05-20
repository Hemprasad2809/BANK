package com.amex.ar.exception;

/**
 * Exception thrown when a payment exceeds the remaining balance on an invoice.
 */
public class OverpaymentException extends RuntimeException {
    public OverpaymentException(String message) {
        super(message);
    }
}
