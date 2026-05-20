package com.amex.ar.service.impl;

import java.util.List;
import java.util.stream.Collectors;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.amex.ar.dto.request.CustomerRequestDTO;
import com.amex.ar.dto.response.CustomerResponseDTO;
import com.amex.ar.dto.response.InvoiceResponseDTO;
import com.amex.ar.entity.Customer;
import com.amex.ar.entity.Invoice;
import com.amex.ar.enums.InvoiceStatus;
import com.amex.ar.exception.CustomerHasUnpaidInvoicesException;
import com.amex.ar.exception.CustomerNotFoundException;
import com.amex.ar.repository.CustomerRepository;
import com.amex.ar.repository.InvoiceRepository;
import com.amex.ar.service.CustomerService;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@Slf4j
@Service
@RequiredArgsConstructor
public class CustomerServiceImpl implements CustomerService {
    private final CustomerRepository customerRepository;
    private final InvoiceRepository invoiceRepository;

    @Override
    public CustomerResponseDTO createCustomer(CustomerRequestDTO requestDTO) {
        Customer customer = Customer.builder()
                .name(requestDTO.getName())
                .email(requestDTO.getEmail())
                .companyName(requestDTO.getCompanyName())
                .build();
        customer = customerRepository.save(customer);
        log.info("Created customer with email: {}", customer.getEmail());
        return toResponseDTO(customer);
    }

    @Override
    @Transactional(readOnly = true)
    public Page<CustomerResponseDTO> getAllCustomers(Pageable pageable) {
        return customerRepository.findAll(pageable)
                .map(this::toResponseDTO);
    }

    @Override
    @Transactional(readOnly = true)
    public CustomerResponseDTO getCustomerById(Long id) {
        Customer customer = customerRepository.findById(id)
                .orElseThrow(() -> new CustomerNotFoundException(id));
        return toResponseDTO(customer);
    }

    @Override
    @Transactional(readOnly = true)
    public List<InvoiceResponseDTO> getInvoicesByCustomerId(Long customerId) {
        if (!customerRepository.existsById(customerId)) {
            throw new CustomerNotFoundException(customerId);
        }
        List<Invoice> invoices = invoiceRepository.findByCustomerId(customerId);
        return invoices.stream().map(this::toInvoiceResponseDTO).collect(Collectors.toList());
    }

    @Override
    public CustomerResponseDTO updateCustomer(Long id, CustomerRequestDTO requestDTO) {
        Customer customer = customerRepository.findById(id)
                .orElseThrow(() -> new CustomerNotFoundException(id));
        customer.setName(requestDTO.getName());
        customer.setEmail(requestDTO.getEmail());
        customer.setCompanyName(requestDTO.getCompanyName());
        customer = customerRepository.save(customer);
        log.info("Updated customer with ID: {}", id);
        return toResponseDTO(customer);
    }

    @Override
    @Transactional
    public void deleteCustomer(Long id) {
        Customer customer = customerRepository.findById(id)
                .orElseThrow(() -> new CustomerNotFoundException(id));
        boolean hasUnpaid = customer.getInvoices() != null && customer.getInvoices().stream()
                .anyMatch(inv -> inv.getStatus() != InvoiceStatus.PAID);
        if (hasUnpaid) {
            throw new CustomerHasUnpaidInvoicesException(id);
        }
        customerRepository.delete(customer);
        log.info("Deleted customer with ID: {}", id);
    }

    // --- Mapping helpers ---
    private CustomerResponseDTO toResponseDTO(Customer customer) {
        int totalInvoices = customer.getInvoices() == null ? 0 : customer.getInvoices().size();
        int unpaidInvoices = customer.getInvoices() == null ? 0 : (int) customer.getInvoices().stream()
                .filter(inv -> inv.getStatus() != InvoiceStatus.PAID)
                .count();
        return CustomerResponseDTO.builder()
                .id(customer.getId())
                .name(customer.getName())
                .email(customer.getEmail())
                .companyName(customer.getCompanyName())
                .createdAt(customer.getCreatedAt())
                .totalInvoices(totalInvoices)
                .unpaidInvoices(unpaidInvoices)
                .build();
    }

    private InvoiceResponseDTO toInvoiceResponseDTO(Invoice invoice) {
        // For now, only basic mapping. Payment details will be handled in InvoiceServiceImpl.
        return InvoiceResponseDTO.builder()
                .id(invoice.getId())
                .invoiceNumber(invoice.getInvoiceNumber())
                .customerName(invoice.getCustomer().getName())
                .totalAmount(invoice.getTotalAmount())
                .paidAmount(invoice.getPaidAmount())
                .remainingAmount(invoice.getRemainingAmount())
                .dueDate(invoice.getDueDate())
                .status(invoice.getStatus())
                .createdAt(invoice.getCreatedAt())
                .payments(null)
                .build();
    }
}
