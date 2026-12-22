package com.ridesure.billing_service;

import java.util.UUID;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class InvoiceService {

    private final InvoiceRepository invoiceRepository;

    public InvoiceService(InvoiceRepository invoiceRepository) {
        this.invoiceRepository = invoiceRepository;
    }

    // If an invoice already exists for this policy, return it instead of creating a duplicate
    @Transactional
    public Invoice createInvoice(CreateInvoiceRequest request) {
        return invoiceRepository.findByPolicyId(request.policyId())
                .orElseGet(() -> invoiceRepository.save(
                        new Invoice(request.policyId(), request.policyNumber(), request.amount())));
    }

    @Transactional(readOnly = true)
    public Invoice getInvoice(UUID id) {
        return invoiceRepository.findById(id)
                .orElseThrow(() -> new InvoiceNotFoundException(id));
    }

    @Transactional
    public Invoice pay(UUID id) {
        Invoice invoice = getInvoice(id);
        invoice.markPaid();
        return invoice;
    }
}