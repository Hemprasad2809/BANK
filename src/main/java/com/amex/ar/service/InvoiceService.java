package com.amex.ar.service;

import java.util.List;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import com.amex.ar.dto.request.InvoiceRequestDTO;
import com.amex.ar.dto.response.InvoiceResponseDTO;

/**
 * Service interface for invoice-related business logic.
 */
public interface InvoiceService {
    InvoiceResponseDTO createInvoice(InvoiceRequestDTO requestDTO);
    Page<InvoiceResponseDTO> getAllInvoices(Pageable pageable, String status);
    InvoiceResponseDTO getInvoiceById(Long id);
    List<InvoiceResponseDTO> getOverdueInvoices();
    InvoiceResponseDTO updateInvoiceStatus(Long id, String status);
    void deleteInvoice(Long id);
}
