package com.amex.ar.repository;

import java.time.LocalDate;
import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.amex.ar.entity.Invoice;
import com.amex.ar.enums.InvoiceStatus;

/**
 * Repository interface for Invoice entity.
 * Provides CRUD operations and custom queries for invoices.
 */
@Repository
public interface InvoiceRepository extends JpaRepository<Invoice, Long> {
    List<Invoice> findByCustomerId(Long customerId);
    List<Invoice> findByStatus(InvoiceStatus status);
    org.springframework.data.domain.Page<Invoice> findByStatus(InvoiceStatus status, org.springframework.data.domain.Pageable pageable);
    List<Invoice> findByDueDateBeforeAndStatusNot(LocalDate date, InvoiceStatus status);
    boolean existsByInvoiceNumber(String invoiceNumber);
}
