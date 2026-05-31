package com.anderson.payment.application.dto;

import com.anderson.payment.domain.model.BillingInterval;
import com.anderson.payment.domain.model.PlanType;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

public record CreateSubscriptionRequest(
    @NotBlank String customerId,
    @NotNull PlanType planType,
    @NotNull BillingInterval interval
) {}
