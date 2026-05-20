package com.amex.ar.service;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import static org.mockito.ArgumentMatchers.any;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import static org.mockito.Mockito.atLeastOnce;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import org.mockito.MockitoAnnotations;
import org.mockito.stubbing.Answer;

import com.amex.ar.dto.request.PaymentRequestDTO;
import com.amex.ar.dto.response.PaymentResponseDTO;
import com.amex.ar.entity.Customer;
import com.amex.ar.entity.Invoice;
import com.amex.ar.entity.Payment;
import com.amex.ar.enums.InvoiceStatus;
import com.amex.ar.enums.PaymentMethod;
import com.amex.ar.exception.InvalidPaymentException;
import com.amex.ar.exception.InvoiceNotFoundException;
import com.amex.ar.exception.InvoicePaidException;
import com.amex.ar.exception.OverpaymentException;
import com.amex.ar.repository.InvoiceRepository;
import com.amex.ar.repository.PaymentRepository;
import com.amex.ar.service.impl.PaymentServiceImpl;

@SuppressWarnings("unused") // setUp is invoked by JUnit via reflection, not direct call
class PaymentServiceTest {

    @Mock
    private InvoiceRepository invoiceRepository;

    @Mock
    private PaymentRepository paymentRepository;

    @InjectMocks
    private PaymentServiceImpl paymentService;

    // Typed answers — avoids "unchecked conversion to @NonNull" warnings on thenAnswer lambdas
    private static final Answer<Payment> RETURN_PAYMENT_ARG =
            invocation -> (Payment) invocation.getArgument(0);

    private static final Answer<Invoice> RETURN_INVOICE_ARG =
            invocation -> (Invoice) invocation.getArgument(0);

    @BeforeEach
    void setUp() {
        MockitoAnnotations.openMocks(this);
    }

    // -----------------------------------------------------------------------
    // Helper: builds a basic invoice stub
    // -----------------------------------------------------------------------
    private Invoice buildInvoice(Long id, Long customerId, BigDecimal total,
                                  InvoiceStatus status, int dueDaysFromNow) {
        Customer customer = new Customer();
        customer.setId(customerId);

        Invoice invoice = new Invoice();
        invoice.setId(id);
        invoice.setCustomer(customer);
        invoice.setTotalAmount(total);
        invoice.setPaidAmount(BigDecimal.ZERO);
        invoice.setRemainingAmount(total);
        invoice.setStatus(status);
        invoice.setDueDate(LocalDate.now().plusDays(dueDaysFromNow));
        return invoice;
    }

    // -----------------------------------------------------------------------
    // 1. Invoice not found → InvoiceNotFoundException
    // -----------------------------------------------------------------------
    @Test
    void testMakePayment_InvoiceNotFound_ShouldThrowInvoiceNotFoundException() {
        Long invoiceId = 999L;

        when(invoiceRepository.findById(invoiceId)).thenReturn(Optional.empty());

        PaymentRequestDTO request = new PaymentRequestDTO();
        request.setInvoiceId(invoiceId);
        request.setAmount(new BigDecimal("50.00"));
        request.setPaymentMethod(PaymentMethod.CREDIT_CARD);

        InvoiceNotFoundException ex = assertThrows(InvoiceNotFoundException.class,
                () -> paymentService.processPayment(request));

        assertNotNull(ex);
        verify(paymentRepository,never()).save(any(Payment.class));
        verify(invoiceRepository, never()).save(any(Invoice.class));
    }

    // -----------------------------------------------------------------------
    // 2. Invoice already PAID → InvoicePaidException  (checked BEFORE amount)
    // -----------------------------------------------------------------------
    @Test
    void testMakePayment_AlreadyPaidInvoice_ShouldThrowInvoicePaidException() {
        Long invoiceId = 5L;
        BigDecimal invoiceAmount = new BigDecimal("100.00");

        Invoice invoice = buildInvoice(invoiceId, 5L, invoiceAmount, InvoiceStatus.PAID, 10);
        invoice.setPaidAmount(invoiceAmount);
        invoice.setRemainingAmount(BigDecimal.ZERO);

        when(invoiceRepository.findById(invoiceId)).thenReturn(Optional.of(invoice));

        PaymentRequestDTO request = new PaymentRequestDTO();
        request.setInvoiceId(invoiceId);
        request.setAmount(new BigDecimal("50.00"));
        request.setPaymentMethod(PaymentMethod.CASH);

        InvoicePaidException ex = assertThrows(InvoicePaidException.class,
                () -> paymentService.processPayment(request));

        assertNotNull(ex);
        verify(paymentRepository, never()).save(any(Payment.class));
        verify(invoiceRepository, never()).save(any(Invoice.class));
    }

    // -----------------------------------------------------------------------
    // 3. Zero amount → InvalidPaymentException  (checked AFTER paid-status)
    // -----------------------------------------------------------------------
    @Test
    void testMakePayment_ZeroAmount_ShouldThrowInvalidPaymentException() {
        Long invoiceId = 4L;

        Invoice invoice = buildInvoice(invoiceId, 4L,
                new BigDecimal("100.00"), InvoiceStatus.PENDING, 2);

        when(invoiceRepository.findById(invoiceId)).thenReturn(Optional.of(invoice));

        PaymentRequestDTO request = new PaymentRequestDTO();
        request.setInvoiceId(invoiceId);
        request.setAmount(BigDecimal.ZERO);
        request.setPaymentMethod(PaymentMethod.CASH);

        InvalidPaymentException ex = assertThrows(InvalidPaymentException.class,
                () -> paymentService.processPayment(request));

        assertNotNull(ex);
        verify(paymentRepository, never()).save(any(Payment.class));
    }

    // -----------------------------------------------------------------------
    // 4. Negative amount → InvalidPaymentException
    // -----------------------------------------------------------------------
    @Test
    void testMakePayment_NegativeAmount_ShouldThrowInvalidPaymentException() {
        Long invoiceId = 4L;

        Invoice invoice = buildInvoice(invoiceId, 4L,
                new BigDecimal("100.00"), InvoiceStatus.PENDING, 2);

        when(invoiceRepository.findById(invoiceId)).thenReturn(Optional.of(invoice));

        PaymentRequestDTO request = new PaymentRequestDTO();
        request.setInvoiceId(invoiceId);
        request.setAmount(new BigDecimal("-10.00"));
        request.setPaymentMethod(PaymentMethod.CASH);

        InvalidPaymentException ex = assertThrows(InvalidPaymentException.class,
                () -> paymentService.processPayment(request));

        assertNotNull(ex);
        verify(paymentRepository, never()).save(any(Payment.class));
    }

    // -----------------------------------------------------------------------
    // 5. Amount exceeds remaining balance → OverpaymentException
    // -----------------------------------------------------------------------
    @Test
    void testMakePayment_AmountExceedsRemainingBalance_ShouldThrowOverpaymentException() {
        Long invoiceId = 3L;
        BigDecimal invoiceAmount = new BigDecimal("100.00");
        BigDecimal paymentAmount = new BigDecimal("150.00");

        Invoice invoice = buildInvoice(invoiceId, 3L,
                invoiceAmount, InvoiceStatus.PENDING, 2);

        when(invoiceRepository.findById(invoiceId)).thenReturn(Optional.of(invoice));

        PaymentRequestDTO request = new PaymentRequestDTO();
        request.setInvoiceId(invoiceId);
        request.setAmount(paymentAmount);
        request.setPaymentMethod(PaymentMethod.CASH);

        OverpaymentException ex = assertThrows(OverpaymentException.class,
                () -> paymentService.processPayment(request));

        assertNotNull(ex);
        verify(paymentRepository, never()).save(any(Payment.class));
    }

    // -----------------------------------------------------------------------
    // 6. Null payment method — service has no null-check on paymentMethod;
    //    Payment is built with null method, saved, and returned successfully.
    //    The response carries a null paymentMethod — no exception is thrown.
    // -----------------------------------------------------------------------
    @Test
    void testMakePayment_NullPaymentMethod_ShouldCompleteWithNullPaymentMethod() {
        Long invoiceId = 7L;
        BigDecimal invoiceAmount = new BigDecimal("100.00");
        BigDecimal paymentAmount = new BigDecimal("50.00");

        Invoice invoice = buildInvoice(invoiceId, 7L,
                invoiceAmount, InvoiceStatus.PENDING, 2);

        when(invoiceRepository.findById(invoiceId)).thenReturn(Optional.of(invoice));
        when(paymentRepository.save(any(Payment.class))).thenAnswer(RETURN_PAYMENT_ARG);
        when(invoiceRepository.save(any(Invoice.class))).thenAnswer(RETURN_INVOICE_ARG);

        PaymentRequestDTO request = new PaymentRequestDTO();
        request.setInvoiceId(invoiceId);
        request.setAmount(paymentAmount);
        request.setPaymentMethod(null);

        PaymentResponseDTO response = paymentService.processPayment(request);

        assertNotNull(response);
        assertEquals(paymentAmount, response.getAmount());
        // Service does not validate paymentMethod — it will be null in the response
        assertEquals(null, response.getPaymentMethod());
        verify(paymentRepository, times(1)).save(any(Payment.class));
        verify(invoiceRepository, times(1)).save(any(Invoice.class));
    }

    // -----------------------------------------------------------------------
    // 7. Partial payment on PENDING invoice → success, status → PARTIALLY_PAID
    // -----------------------------------------------------------------------
    @Test
    void testMakePartialPayment_PendingInvoice_ShouldSucceedAndMarkPartiallyPaid() {
        Long invoiceId = 2L;
        BigDecimal invoiceAmount = new BigDecimal("200.00");
        BigDecimal paymentAmount = new BigDecimal("50.00");

        Invoice invoice = buildInvoice(invoiceId, 2L,
                invoiceAmount, InvoiceStatus.PENDING, 5);

        when(invoiceRepository.findById(invoiceId)).thenReturn(Optional.of(invoice));
        when(paymentRepository.save(any(Payment.class))).thenAnswer(RETURN_PAYMENT_ARG);
        when(invoiceRepository.save(any(Invoice.class))).thenAnswer(RETURN_INVOICE_ARG);

        PaymentRequestDTO request = new PaymentRequestDTO();
        request.setInvoiceId(invoiceId);
        request.setAmount(paymentAmount);
        request.setPaymentMethod(PaymentMethod.CASH);

        PaymentResponseDTO response = paymentService.processPayment(request);

        assertNotNull(response);
        assertEquals(paymentAmount, response.getAmount());
        assertEquals(PaymentMethod.CASH, response.getPaymentMethod());
        // Remaining = 200 - 50 = 150 → PARTIALLY_PAID
        assertEquals(InvoiceStatus.PARTIALLY_PAID, invoice.getStatus());
        assertEquals(new BigDecimal("150.00"), invoice.getRemainingAmount());
        verify(paymentRepository, times(1)).save(any(Payment.class));
        verify(invoiceRepository, times(1)).save(any(Invoice.class));
    }

    // -----------------------------------------------------------------------
    // 8. Full payment on PENDING invoice → success, status → PAID
    // -----------------------------------------------------------------------
    @Test
    void testMakeFullPayment_PendingInvoice_ShouldSucceedAndMarkPaid() {
        Long invoiceId = 1L;
        BigDecimal invoiceAmount = new BigDecimal("100.00");

        Invoice invoice = buildInvoice(invoiceId, 1L,
                invoiceAmount, InvoiceStatus.PENDING, 10);

        when(invoiceRepository.findById(invoiceId)).thenReturn(Optional.of(invoice));
        when(paymentRepository.save(any(Payment.class))).thenAnswer(RETURN_PAYMENT_ARG);
        when(invoiceRepository.save(any(Invoice.class))).thenAnswer(RETURN_INVOICE_ARG);

        PaymentRequestDTO request = new PaymentRequestDTO();
        request.setInvoiceId(invoiceId);
        request.setAmount(invoiceAmount);
        request.setPaymentMethod(PaymentMethod.BANK_TRANSFER);

        PaymentResponseDTO response = paymentService.processPayment(request);

        assertNotNull(response);
        assertEquals(invoiceAmount, response.getAmount());
        assertEquals(PaymentMethod.BANK_TRANSFER, response.getPaymentMethod());
        // Remaining = 0 → PAID
        assertEquals(InvoiceStatus.PAID, invoice.getStatus());
        // Use compareTo instead of assertEquals — BigDecimal.equals() checks scale too
        // (0 != 0.00), but compareTo correctly treats them as equal
        assertEquals(0, invoice.getRemainingAmount().compareTo(BigDecimal.ZERO));
        verify(paymentRepository, times(1)).save(any(Payment.class));
        verify(invoiceRepository, times(1)).save(any(Invoice.class));
    }

    // -----------------------------------------------------------------------
    // 9. Full payment on OVERDUE invoice → success, status → PAID
    // -----------------------------------------------------------------------
    @Test
    void testMakeFullPayment_OverdueInvoice_ShouldSucceedAndMarkPaid() {
        Long invoiceId = 6L;
        BigDecimal invoiceAmount = new BigDecimal("100.00");

        Invoice invoice = buildInvoice(invoiceId, 6L,
                invoiceAmount, InvoiceStatus.OVERDUE, -5); // past due

        when(invoiceRepository.findById(invoiceId)).thenReturn(Optional.of(invoice));
        when(paymentRepository.save(any(Payment.class))).thenAnswer(RETURN_PAYMENT_ARG);
        when(invoiceRepository.save(any(Invoice.class))).thenAnswer(RETURN_INVOICE_ARG);

        PaymentRequestDTO request = new PaymentRequestDTO();
        request.setInvoiceId(invoiceId);
        request.setAmount(invoiceAmount);
        request.setPaymentMethod(PaymentMethod.BANK_TRANSFER);

        PaymentResponseDTO response = paymentService.processPayment(request);

        assertNotNull(response);
        assertEquals(invoiceAmount, response.getAmount());
        assertEquals(PaymentMethod.BANK_TRANSFER, response.getPaymentMethod());
        assertEquals(InvoiceStatus.PAID, invoice.getStatus());
        assertEquals(0, invoice.getRemainingAmount().compareTo(BigDecimal.ZERO));
        verify(paymentRepository, times(1)).save(any(Payment.class));
        verify(invoiceRepository, times(1)).save(any(Invoice.class));
    }
}
