package com.amex.ar.exception;

/**
 * Exception thrown when an invoice is not found in the system.
 */
public class InvoiceNotFoundException extends RuntimeException {
    public InvoiceNotFoundException(Long invoiceId) {
        super("Invoice not found with ID: " + invoiceId);
    }

    public InvoiceNotFoundException(String message) {
        super(message);
    }
}
