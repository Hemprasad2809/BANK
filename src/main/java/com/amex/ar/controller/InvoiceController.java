package com.amex.ar.controller;

import java.util.List;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.amex.ar.dto.request.InvoiceRequestDTO;
import com.amex.ar.dto.response.InvoiceResponseDTO;
import com.amex.ar.service.InvoiceService;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/api/v1/invoices")
@RequiredArgsConstructor
@Tag(name = "Invoice Controller", description = "Endpoints for managing invoices")
public class InvoiceController {
    private final InvoiceService invoiceService;

    @Operation(summary = "Create a new invoice for a customer", responses = {
            @ApiResponse(responseCode = "201", description = "Invoice created successfully"),
            @ApiResponse(responseCode = "400", description = "Validation error")
    })
    @PostMapping
    public ResponseEntity<InvoiceResponseDTO> createInvoice(@Valid @RequestBody InvoiceRequestDTO requestDTO) {
        InvoiceResponseDTO response = invoiceService.createInvoice(requestDTO);
        return new ResponseEntity<>(response, HttpStatus.CREATED);
    }

    @Operation(summary = "Get all invoices (paginated, filterable by status)", responses = {
            @ApiResponse(responseCode = "200", description = "List of invoices")
    })
    @GetMapping
    public ResponseEntity<Page<InvoiceResponseDTO>> getAllInvoices(Pageable pageable, @RequestParam(required = false) String status) {
        Page<InvoiceResponseDTO> invoices = invoiceService.getAllInvoices(pageable, status);
        return ResponseEntity.ok(invoices);
    }

    @Operation(summary = "Get invoice by ID with full payment history", responses = {
            @ApiResponse(responseCode = "200", description = "Invoice found"),
            @ApiResponse(responseCode = "404", description = "Invoice not found")
    })
    @GetMapping("/{id}")
    public ResponseEntity<InvoiceResponseDTO> getInvoiceById(@PathVariable Long id) {
        InvoiceResponseDTO invoice = invoiceService.getInvoiceById(id);
        return ResponseEntity.ok(invoice);
    }

    @Operation(summary = "Get all OVERDUE invoices", responses = {
            @ApiResponse(responseCode = "200", description = "List of overdue invoices")
    })
    @GetMapping("/overdue")
    public ResponseEntity<List<InvoiceResponseDTO>> getOverdueInvoices() {
        List<InvoiceResponseDTO> overdue = invoiceService.getOverdueInvoices();
        return ResponseEntity.ok(overdue);
    }

    @Operation(summary = "Manually override invoice status (admin)", responses = {
            @ApiResponse(responseCode = "200", description = "Invoice status updated"),
            @ApiResponse(responseCode = "404", description = "Invoice not found")
    })
    @PatchMapping("/{id}/status")
    public ResponseEntity<InvoiceResponseDTO> updateInvoiceStatus(@PathVariable Long id, @RequestParam String status) {
        InvoiceResponseDTO updated = invoiceService.updateInvoiceStatus(id, status);
        return ResponseEntity.ok(updated);
    }

    @Operation(summary = "Delete invoice (only if status is PENDING and no payments exist)", responses = {
            @ApiResponse(responseCode = "204", description = "Invoice deleted successfully"),
            @ApiResponse(responseCode = "400", description = "Cannot delete invoice unless status is PENDING and no payments exist")
    })
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteInvoice(@PathVariable Long id) {
        invoiceService.deleteInvoice(id);
        return ResponseEntity.noContent().build();
    }
}
