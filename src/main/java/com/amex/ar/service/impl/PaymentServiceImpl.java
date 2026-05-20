package com.amex.ar.service.impl;

import java.math.BigDecimal;
import java.util.List;
import java.util.stream.Collectors;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.amex.ar.dto.request.PaymentRequestDTO;
import com.amex.ar.dto.response.PaymentResponseDTO;
import com.amex.ar.entity.Invoice;
import com.amex.ar.entity.Payment;
import com.amex.ar.enums.InvoiceStatus;
import com.amex.ar.exception.InvalidPaymentException;
import com.amex.ar.exception.InvoiceNotFoundException;
import com.amex.ar.exception.InvoicePaidException;
import com.amex.ar.exception.OverpaymentException;
import com.amex.ar.exception.PaymentNotFoundException;
import com.amex.ar.repository.InvoiceRepository;
import com.amex.ar.repository.PaymentRepository;
import com.amex.ar.service.PaymentService;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@Slf4j
@Service
@RequiredArgsConstructor
public class PaymentServiceImpl implements PaymentService {
    private final PaymentRepository paymentRepository;
    private final InvoiceRepository invoiceRepository;

    @Override
    @Transactional
    public PaymentResponseDTO processPayment(PaymentRequestDTO requestDTO) {
        Invoice invoice = invoiceRepository.findById(requestDTO.getInvoiceId())
                .orElseThrow(() -> new InvoiceNotFoundException(requestDTO.getInvoiceId()));

        if (invoice.getStatus() == InvoiceStatus.PAID) {
            throw new InvoicePaidException("Invoice is already fully paid");
        }

        BigDecimal amount = requestDTO.getAmount();
        if (amount == null || amount.compareTo(BigDecimal.ZERO) <= 0) {
            throw new InvalidPaymentException("Payment amount must be positive");
        }
        if (amount.compareTo(invoice.getRemainingAmount()) > 0) {
            log.error("Overpayment attempted on invoice {}. Tried: {}, Remaining: {}", invoice.getInvoiceNumber(), amount, invoice.getRemainingAmount());
            throw new OverpaymentException("Payment exceeds remaining balance of " + invoice.getRemainingAmount());
        }

        invoice.setPaidAmount(invoice.getPaidAmount().add(amount));
        invoice.setRemainingAmount(invoice.getTotalAmount().subtract(invoice.getPaidAmount()));
        if (invoice.getRemainingAmount().compareTo(BigDecimal.ZERO) == 0) {
            invoice.setStatus(InvoiceStatus.PAID);
        } else {
            invoice.setStatus(InvoiceStatus.PARTIALLY_PAID);
        }

        Payment payment = Payment.builder()
                .amount(amount)
                .paymentMethod(requestDTO.getPaymentMethod())
                .invoice(invoice)
                .build();
        payment = paymentRepository.save(payment);
        invoiceRepository.save(invoice);

        log.info("Payment of {} processed for invoice {}. Remaining: {}", amount, invoice.getInvoiceNumber(), invoice.getRemainingAmount());
        return toResponseDTO(payment);
    }

    @Override
    @Transactional(readOnly = true)
    public Page<PaymentResponseDTO> getAllPayments(Pageable pageable) {
        return paymentRepository.findAll(pageable).map(this::toResponseDTO);
    }

    @Override
    @Transactional(readOnly = true)
    public PaymentResponseDTO getPaymentById(Long id) {
        Payment payment = paymentRepository.findById(id)
                .orElseThrow(() -> new PaymentNotFoundException(id));
        return toResponseDTO(payment);
    }

    @Override
    @Transactional(readOnly = true)
    public List<PaymentResponseDTO> getPaymentsByInvoiceId(Long invoiceId) {
        if (!invoiceRepository.existsById(invoiceId)) {
            throw new InvoiceNotFoundException(invoiceId);
        }
        List<Payment> payments = paymentRepository.findByInvoiceId(invoiceId);
        return payments.stream().map(this::toResponseDTO).collect(Collectors.toList());
    }

    // --- Mapping helper ---
    private PaymentResponseDTO toResponseDTO(Payment payment) {
        return PaymentResponseDTO.builder()
                .id(payment.getId())
                .invoiceNumber(payment.getInvoice().getInvoiceNumber())
                .amount(payment.getAmount())
                .paymentMethod(payment.getPaymentMethod())
                .paymentDate(payment.getPaymentDate())
                .build();
    }
}
