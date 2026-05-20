package com.amex.ar.service.impl;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.Collections;
import java.util.List;
import java.util.stream.Collectors;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.amex.ar.dto.request.InvoiceRequestDTO;
import com.amex.ar.dto.response.InvoiceResponseDTO;
import com.amex.ar.dto.response.PaymentResponseDTO;
import com.amex.ar.entity.Customer;
import com.amex.ar.entity.Invoice;
import com.amex.ar.entity.Payment;
import com.amex.ar.enums.InvoiceStatus;
import com.amex.ar.exception.CustomerNotFoundException;
import com.amex.ar.exception.InvoiceNotFoundException;
import com.amex.ar.exception.InvoicePaidException;
import com.amex.ar.repository.CustomerRepository;
import com.amex.ar.repository.InvoiceRepository;
import com.amex.ar.repository.PaymentRepository;
import com.amex.ar.service.InvoiceService;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@Slf4j
@Service
@RequiredArgsConstructor
public class InvoiceServiceImpl implements InvoiceService {
    private final InvoiceRepository invoiceRepository;
    private final CustomerRepository customerRepository;
    private final PaymentRepository paymentRepository;

    @Override
    @Transactional
    public InvoiceResponseDTO createInvoice(InvoiceRequestDTO requestDTO) {
        Customer customer = customerRepository.findById(requestDTO.getCustomerId())
                .orElseThrow(() -> new CustomerNotFoundException(requestDTO.getCustomerId()));
        log.info("Creating invoice for customer ID: {}", customer.getId());

        long invoiceCount = invoiceRepository.count();
        String invoiceNumber = String.format("INV-%04d", invoiceCount + 1);

        Invoice invoice = Invoice.builder()
                .invoiceNumber(invoiceNumber)
                .totalAmount(requestDTO.getTotalAmount())
                .paidAmount(BigDecimal.ZERO)
                .remainingAmount(requestDTO.getTotalAmount())
                .dueDate(requestDTO.getDueDate())
                .status(InvoiceStatus.PENDING)
                .customer(customer)
                .build();
        invoice = invoiceRepository.save(invoice);
        return toResponseDTO(invoice);
    }

    @Override
    @Transactional(readOnly = true)
    public Page<InvoiceResponseDTO> getAllInvoices(Pageable pageable, String status) {
        if (status != null) {
            InvoiceStatus invoiceStatus;
            try {
                invoiceStatus = InvoiceStatus.valueOf(status);
            } catch (IllegalArgumentException e) {
                return Page.empty();
            }
            return invoiceRepository.findByStatus(invoiceStatus, pageable).map(this::toResponseDTO);
        }
        return invoiceRepository.findAll(pageable).map(this::toResponseDTO);
    }

    @Override
    @Transactional(readOnly = true)
    public InvoiceResponseDTO getInvoiceById(Long id) {
        Invoice invoice = invoiceRepository.findById(id)
                .orElseThrow(() -> new InvoiceNotFoundException(id));
        return toResponseDTO(invoice);
    }

    @Override
    @Transactional(readOnly = true)
    public List<InvoiceResponseDTO> getOverdueInvoices() {
        List<Invoice> overdue = invoiceRepository.findByDueDateBeforeAndStatusNot(LocalDate.now(), InvoiceStatus.PAID);
        return overdue.stream().map(this::toResponseDTO).collect(Collectors.toList());
    }

    @Override
    @Transactional
    public InvoiceResponseDTO updateInvoiceStatus(Long id, String status) {
        Invoice invoice = invoiceRepository.findById(id)
                .orElseThrow(() -> new InvoiceNotFoundException(id));
        if (invoice.getStatus() == InvoiceStatus.PAID) {
            throw new InvoicePaidException("Invoice is already fully paid");
        }
        InvoiceStatus newStatus = InvoiceStatus.valueOf(status);
        invoice.setStatus(newStatus);
        invoice = invoiceRepository.save(invoice);
        return toResponseDTO(invoice);
    }

    @Override
    @Transactional
    public void deleteInvoice(Long id) {
        Invoice invoice = invoiceRepository.findById(id)
                .orElseThrow(() -> new InvoiceNotFoundException(id));
        if (invoice.getStatus() != InvoiceStatus.PENDING ||
                (invoice.getPayments() != null && !invoice.getPayments().isEmpty())) {
            throw new InvoicePaidException("Cannot delete invoice unless status is PENDING and no payments exist");
        }
        invoiceRepository.delete(invoice);
        log.info("Deleted invoice with ID: {}", id);
    }

    // --- Mapping helper ---
    private InvoiceResponseDTO toResponseDTO(Invoice invoice) {
        List<PaymentResponseDTO> payments = invoice.getPayments() == null ? Collections.emptyList() :
                invoice.getPayments().stream().map(this::toPaymentResponseDTO).collect(Collectors.toList());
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
                .payments(payments)
                .build();
    }

    private PaymentResponseDTO toPaymentResponseDTO(Payment payment) {
        return PaymentResponseDTO.builder()
                .id(payment.getId())
                .invoiceNumber(payment.getInvoice().getInvoiceNumber())
                .amount(payment.getAmount())
                .paymentMethod(payment.getPaymentMethod())
                .paymentDate(payment.getPaymentDate())
                .build();
    }
}
