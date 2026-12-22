package com.ridesure.billing_service;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.UUID;

public record InvoiceResponse(
        UUID id,
        UUID policyId,
        String policyNumber,
        BigDecimal amount,
        InvoiceStatus status,
        LocalDate dueDate) {

    public static InvoiceResponse from(Invoice i) {
        return new InvoiceResponse(i.getId(), i.getPolicyId(), i.getPolicyNumber(),
                i.getAmount(), i.getStatus(), i.getDueDate());
    }
}