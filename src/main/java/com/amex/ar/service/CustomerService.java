package com.amex.ar.service;

import java.util.List;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import com.amex.ar.dto.request.CustomerRequestDTO;
import com.amex.ar.dto.response.CustomerResponseDTO;
import com.amex.ar.dto.response.InvoiceResponseDTO;

/**
 * Service interface for customer-related business logic.
 */
public interface CustomerService {
    CustomerResponseDTO createCustomer(CustomerRequestDTO requestDTO);
    Page<CustomerResponseDTO> getAllCustomers(Pageable pageable);
    CustomerResponseDTO getCustomerById(Long id);
    List<InvoiceResponseDTO> getInvoicesByCustomerId(Long customerId);
    CustomerResponseDTO updateCustomer(Long id, CustomerRequestDTO requestDTO);
    void deleteCustomer(Long id);
}
