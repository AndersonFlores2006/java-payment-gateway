package com.anderson.payment.application.dto;

import com.anderson.payment.domain.model.InvoiceStatus;
import com.anderson.payment.domain.model.SupportedCurrency;

import java.math.BigDecimal;
import java.time.Instant;

public record InvoiceResponse(
    Long id,
    Long subscriptionId,
    String customerId,
    BigDecimal amount,
    SupportedCurrency currency,
    InvoiceStatus status,
    String description,
    String pdfUrl,
    Instant dueDate,
    Instant createdAt
) {}
