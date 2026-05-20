package com.amex.ar.exception;

/**
 * Exception thrown when a payment is attempted on an already fully paid invoice.
 */
public class InvoicePaidException extends RuntimeException {
    public InvoicePaidException(String message) {
        super(message);
    }
}
