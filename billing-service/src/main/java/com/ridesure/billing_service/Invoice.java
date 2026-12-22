package com.ridesure.billing_service;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.UUID;

import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

@Entity
@Table(name = "invoice")
public class Invoice {

    @Id
    private UUID id;

    private UUID policyId;
    private String policyNumber;
    private BigDecimal amount;

    @Enumerated(EnumType.STRING)
    private InvoiceStatus status;

    private LocalDate dueDate;

    protected Invoice() {
        // JPA needs an empty constructor
    }

    public Invoice(UUID policyId, String policyNumber, BigDecimal amount) {
        this.id = UUID.randomUUID();
        this.policyId = policyId;
        this.policyNumber = policyNumber;
        this.amount = amount;
        this.status = InvoiceStatus.PENDING;
        this.dueDate = LocalDate.now().plusDays(15);
    }

    public void markPaid() {
        if (status != InvoiceStatus.PENDING) {
            throw new IllegalStateException("Only a pending invoice can be paid, but this one is " + status);
        }
        status = InvoiceStatus.PAID;
    }

    public UUID getId() { return id; }
    public UUID getPolicyId() { return policyId; }
    public String getPolicyNumber() { return policyNumber; }
    public BigDecimal getAmount() { return amount; }
    public InvoiceStatus getStatus() { return status; }
    public LocalDate getDueDate() { return dueDate; }
}