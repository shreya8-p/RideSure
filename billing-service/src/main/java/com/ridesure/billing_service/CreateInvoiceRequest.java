package com.ridesure.billing_service;

import java.math.BigDecimal;
import java.util.UUID;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

public record CreateInvoiceRequest(
        @NotNull UUID policyId,
        @NotBlank String policyNumber,
        @NotNull @Positive BigDecimal amount) {
}