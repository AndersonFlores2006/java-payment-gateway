package com.anderson.payment.application.dto;

import com.anderson.payment.domain.model.PlanType;
import com.anderson.payment.domain.model.SubscriptionStatus;

import java.math.BigDecimal;
import java.time.Instant;

public record SubscriptionResponse(
    Long id,
    String customerId,
    PlanType planType,
    SubscriptionStatus status,
    Instant startedAt,
    Instant currentPeriodStart,
    Instant currentPeriodEnd,
    Instant trialEnd,
    BigDecimal proratedAmount,
    Instant createdAt
) {}
