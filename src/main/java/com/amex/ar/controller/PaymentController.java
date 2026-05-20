package com.amex.ar.controller;

import java.util.List;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.amex.ar.dto.request.PaymentRequestDTO;
import com.amex.ar.dto.response.PaymentResponseDTO;
import com.amex.ar.service.PaymentService;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/api/v1/payments")
@RequiredArgsConstructor
@Tag(name = "Payment Controller", description = "Endpoints for managing payments")
public class PaymentController {
    private final PaymentService paymentService;

    @Operation(summary = "Process a payment against an invoice", responses = {
            @ApiResponse(responseCode = "201", description = "Payment processed successfully"),
            @ApiResponse(responseCode = "400", description = "Validation or business error")
    })
    @PostMapping
    public ResponseEntity<PaymentResponseDTO> processPayment(@Valid @RequestBody PaymentRequestDTO requestDTO) {
        PaymentResponseDTO response = paymentService.processPayment(requestDTO);
        return new ResponseEntity<>(response, HttpStatus.CREATED);
    }

    @Operation(summary = "Get all payments (paginated)", responses = {
            @ApiResponse(responseCode = "200", description = "List of payments")
    })
    @GetMapping
    public ResponseEntity<Page<PaymentResponseDTO>> getAllPayments(Pageable pageable) {
        Page<PaymentResponseDTO> payments = paymentService.getAllPayments(pageable);
        return ResponseEntity.ok(payments);
    }

    @Operation(summary = "Get payment by ID", responses = {
            @ApiResponse(responseCode = "200", description = "Payment found"),
            @ApiResponse(responseCode = "404", description = "Payment not found")
    })
    @GetMapping("/{id}")
    public ResponseEntity<PaymentResponseDTO> getPaymentById(@PathVariable Long id) {
        PaymentResponseDTO payment = paymentService.getPaymentById(id);
        return ResponseEntity.ok(payment);
    }

    @Operation(summary = "Get all payments for a specific invoice", responses = {
            @ApiResponse(responseCode = "200", description = "List of payments for invoice")
    })
    @GetMapping("/invoice/{id}")
    public ResponseEntity<List<PaymentResponseDTO>> getPaymentsByInvoiceId(@PathVariable Long id) {
        List<PaymentResponseDTO> payments = paymentService.getPaymentsByInvoiceId(id);
        return ResponseEntity.ok(payments);
    }
}
