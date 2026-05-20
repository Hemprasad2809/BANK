package com.amex.ar.enums;

/**
 * Enum representing the allowed payment methods for invoices.
 * Ensures only valid payment types are used in the system.
 */
public enum PaymentMethod {
    CREDIT_CARD,    // Payment made by credit card
    BANK_TRANSFER,  // Payment made by bank transfer
    CHECK,          // Payment made by check
    CASH            // Payment made by cash
}
