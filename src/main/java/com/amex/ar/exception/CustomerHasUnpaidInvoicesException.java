package com.amex.ar.exception;

/**
 * Exception thrown when attempting to delete a customer who has unpaid invoices.
 */
public class CustomerHasUnpaidInvoicesException extends RuntimeException {
    public CustomerHasUnpaidInvoicesException(Long customerId) {
        super("Cannot delete customer with ID: " + customerId + " because they have unpaid invoices.");
    }

    public CustomerHasUnpaidInvoicesException(String message) {
        super(message);
    }
}
