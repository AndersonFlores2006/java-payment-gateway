package com.anderson.payment.application.dto;

import java.time.Instant;

public record PlanResponse(
    Long id,
    String name,
    java.math.BigDecimal price,
    String currency,
    String interval,
    Integer trialDays,
    Instant createdAt
) {}
