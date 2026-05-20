package com.amex.ar.service;

import java.time.LocalDate;
import java.util.List;

import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import com.amex.ar.entity.Invoice;
import com.amex.ar.enums.InvoiceStatus;
import com.amex.ar.repository.InvoiceRepository;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

/**
 * Scheduled job to mark overdue invoices every day at midnight.
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class OverdueInvoiceScheduler {
    private final InvoiceRepository invoiceRepository;

    @Scheduled(cron = "0 0 0 * * *")
    @Transactional
    public void markOverdueInvoices() {
        List<Invoice> overdueInvoices = invoiceRepository.findByDueDateBeforeAndStatusNot(LocalDate.now(), InvoiceStatus.PAID);
        int count = 0;
        for (Invoice invoice : overdueInvoices) {
            if (invoice.getStatus() != InvoiceStatus.OVERDUE) {
                invoice.setStatus(InvoiceStatus.OVERDUE);
                invoiceRepository.save(invoice);
                log.warn("Invoice {} is now OVERDUE", invoice.getInvoiceNumber());
                count++;
            }
        }
        if (count > 0) {
            log.warn("{} invoices marked as OVERDUE by scheduler", count);
        }
    }
}
