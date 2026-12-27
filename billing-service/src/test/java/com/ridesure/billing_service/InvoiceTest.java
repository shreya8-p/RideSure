package com.ridesure.billing_service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.UUID;

import org.junit.jupiter.api.Test;

class InvoiceTest {

    private Invoice newInvoice() {
        return new Invoice(UUID.randomUUID(), "RS-TEST0001", new BigDecimal("2400.00"));
    }

    @Test
    void newInvoiceIsPending() {
        assertEquals(InvoiceStatus.PENDING, newInvoice().getStatus());
    }

    @Test
    void dueDateIsFifteenDaysAway() {
        assertEquals(LocalDate.now().plusDays(15), newInvoice().getDueDate());
    }

    @Test
    void pendingInvoiceCanBePaid() {
        Invoice invoice = newInvoice();
        invoice.markPaid();
        assertEquals(InvoiceStatus.PAID, invoice.getStatus());
    }

    @Test
    void paidInvoiceCannotBePaidAgain() {
        Invoice invoice = newInvoice();
        invoice.markPaid();
        assertThrows(IllegalStateException.class, invoice::markPaid);
    }
}
