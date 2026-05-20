package com.amex.ar.dto.response;

import java.time.LocalDateTime;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

/**
 * DTO for sending customer data in API responses.
 * Includes summary fields for invoice counts.
 */
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class CustomerResponseDTO {
    private Long id;
    private String name;
    private String email;
    private String companyName;
    private LocalDateTime createdAt;
    private int totalInvoices;
    private int unpaidInvoices;
}
