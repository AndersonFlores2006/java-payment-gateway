package com.anderson.payment.application.service;

import com.anderson.payment.application.dto.*;
import com.anderson.payment.domain.model.*;
import com.anderson.payment.domain.repository.InvoiceRepository;
import com.anderson.payment.domain.repository.PlanRepository;
import com.anderson.payment.domain.repository.SubscriptionRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
@Slf4j
public class SubscriptionService {

    private final SubscriptionRepository subscriptionRepository;
    private final PlanRepository planRepository;
    private final InvoiceRepository invoiceRepository;
    private final BillingService billingService;

    @Transactional
    public SubscriptionResponse createSubscription(CreateSubscriptionRequest request) {
        Plan plan = planRepository.findByName(request.planType())
                .orElseThrow(() -> new IllegalArgumentException("Plan not found: " + request.planType()));

        List<SubscriptionStatus> activeStatuses = List.of(SubscriptionStatus.ACTIVE, SubscriptionStatus.TRIAL);
        subscriptionRepository.findByCustomerIdAndStatusIn(request.customerId(), activeStatuses)
                .ifPresent(sub -> {
                    throw new IllegalStateException("Customer already has an active subscription");
                });

        Instant now = Instant.now();
        Instant trialEnd = (plan.getTrialDays() != null && plan.getTrialDays() > 0)
                ? now.plus(plan.getTrialDays(), ChronoUnit.DAYS)
                : null;

        SubscriptionStatus initialStatus = trialEnd != null ? SubscriptionStatus.TRIAL : SubscriptionStatus.ACTIVE;
        Instant currentPeriodEnd = calculatePeriodEnd(now, plan, request.interval());

        Subscription subscription = Subscription.builder()
                .customerId(request.customerId())
                .plan(plan)
                .status(initialStatus)
                .startedAt(now)
                .currentPeriodStart(now)
                .currentPeriodEnd(currentPeriodEnd)
                .trialStart(trialEnd != null ? now : null)
                .trialEnd(trialEnd)
                .build();

        Subscription saved = subscriptionRepository.save(subscription);

        if (initialStatus == SubscriptionStatus.ACTIVE) {
            billingService.generateInvoice(saved, plan.getPrice(), "Subscription charge");
        }

        log.info("Created subscription {} for customer {}", saved.getId(), saved.getCustomerId());
        return toResponse(saved);
    }

    @Transactional
    public SubscriptionResponse changePlan(Long subscriptionId, ChangePlanRequest request) {
        Subscription subscription = subscriptionRepository.findById(subscriptionId)
                .orElseThrow(() -> new IllegalArgumentException("Subscription not found"));

        Plan newPlan = planRepository.findByName(request.newPlanType())
                .orElseThrow(() -> new IllegalArgumentException("Plan not found: " + request.newPlanType()));

        if (request.immediate() && subscription.isActive()) {
            BigDecimal unused = billingService.calculateUnusedAmount(subscription);
            BigDecimal newPrice = newPlan.getPrice();
            BigDecimal prorated = newPrice.subtract(unused).setScale(2, RoundingMode.HALF_UP);
            if (prorated.compareTo(BigDecimal.ZERO) < 0) {
                prorated = BigDecimal.ZERO;
            }
            subscription.setProratedAmount(prorated);
            billingService.generateInvoice(subscription, prorated, "Prorated plan change to " + newPlan.getName());
        }

        subscription.setPlan(newPlan);
        subscription.setCurrentPeriodEnd(calculatePeriodEnd(Instant.now(), newPlan, subscription.getPlan().getInterval()));
        Subscription updated = subscriptionRepository.save(subscription);
        return toResponse(updated);
    }

    @Transactional
    public SubscriptionResponse cancelSubscription(Long subscriptionId) {
        Subscription subscription = subscriptionRepository.findById(subscriptionId)
                .orElseThrow(() -> new IllegalArgumentException("Subscription not found"));

        subscription.setStatus(SubscriptionStatus.CANCELLED);
        subscription.setCancelledAt(Instant.now());
        Subscription updated = subscriptionRepository.save(subscription);
        log.info("Cancelled subscription {}", subscriptionId);
        return toResponse(updated);
    }

    @Transactional(readOnly = true)
    public SubscriptionResponse getSubscription(Long id) {
        Subscription subscription = subscriptionRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Subscription not found"));
        return toResponse(subscription);
    }

    @Transactional(readOnly = true)
    public List<SubscriptionResponse> listByCustomer(String customerId) {
        return subscriptionRepository.findByCustomerId(customerId).stream()
                .map(this::toResponse)
                .toList();
    }

    private Instant calculatePeriodEnd(Instant start, Plan plan, BillingInterval interval) {
        BillingInterval effectiveInterval = (interval != null) ? interval : plan.getInterval();
        if (effectiveInterval == BillingInterval.YEARLY) {
            return start.plus(365, ChronoUnit.DAYS);
        }
        return start.plus(30, ChronoUnit.DAYS);
    }

    private SubscriptionResponse toResponse(Subscription s) {
        return new SubscriptionResponse(
                s.getId(),
                s.getCustomerId(),
                s.getPlan().getName(),
                s.getStatus(),
                s.getStartedAt(),
                s.getCurrentPeriodStart(),
                s.getCurrentPeriodEnd(),
                s.getTrialEnd(),
                s.getProratedAmount(),
                s.getCreatedAt()
        );
    }
}
