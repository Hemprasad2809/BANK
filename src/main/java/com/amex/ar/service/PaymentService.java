package com.amex.ar.service;

import java.util.List;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import com.amex.ar.dto.request.PaymentRequestDTO;
import com.amex.ar.dto.response.PaymentResponseDTO;

/**
 * Service interface for payment-related business logic.
 */
public interface PaymentService {
    PaymentResponseDTO processPayment(PaymentRequestDTO requestDTO);
    Page<PaymentResponseDTO> getAllPayments(Pageable pageable);
    PaymentResponseDTO getPaymentById(Long id);
    List<PaymentResponseDTO> getPaymentsByInvoiceId(Long invoiceId);
}
