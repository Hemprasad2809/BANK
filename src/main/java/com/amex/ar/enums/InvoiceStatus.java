package com.amex.ar.enums;

/**
 * Enum representing the status of an invoice in the Accounts Receivable system.
 * Helps track the lifecycle of each invoice.
 */
public enum InvoiceStatus {
    PENDING,         // Invoice created, awaiting payment
    PARTIALLY_PAID,  // Some payment received, not fully paid
    PAID,            // Fully paid
    OVERDUE          // Past due date and not fully paid
}
