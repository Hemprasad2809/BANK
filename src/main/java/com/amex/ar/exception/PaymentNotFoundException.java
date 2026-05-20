package com.amex.ar.exception;

/**
 * Exception thrown when a payment is not found in the system.
 */
public class PaymentNotFoundException extends RuntimeException {
    public PaymentNotFoundException(Long paymentId) {
        super("Payment not found with ID: " + paymentId);
    }

    public PaymentNotFoundException(String message) {
        super(message);
    }
}
