package com.amex.ar.dto.response;

import com.amex.ar.enums.InvoiceStatus;
import lombok.*;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

/**
 * DTO for sending invoice data in API responses.
 * Includes payment history and customer name.
 */
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class InvoiceResponseDTO {
    private Long id;
    private String invoiceNumber;
    private String customerName;
    private BigDecimal totalAmount;
    private BigDecimal paidAmount;
    private BigDecimal remainingAmount;
    private LocalDate dueDate;
    private InvoiceStatus status;
    private LocalDateTime createdAt;
    private List<PaymentResponseDTO> payments;
}
