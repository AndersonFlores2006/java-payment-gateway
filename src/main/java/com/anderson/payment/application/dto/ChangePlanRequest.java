package com.anderson.payment.application.dto;

import com.anderson.payment.domain.model.PlanType;
import jakarta.validation.constraints.NotNull;

public record ChangePlanRequest(
    @NotNull PlanType newPlanType,
    boolean immediate
) {}
