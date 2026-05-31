package com.anderson.payment.interfaces.rest;

import com.anderson.payment.application.dto.*;
import com.anderson.payment.application.service.SubscriptionService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/subscriptions")
@RequiredArgsConstructor
public class SubscriptionController {

    private final SubscriptionService subscriptionService;

    @PostMapping
    public ResponseEntity<SubscriptionResponse> create(@RequestBody @Valid CreateSubscriptionRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(subscriptionService.createSubscription(request));
    }

    @PostMapping("/{id}/change-plan")
    public ResponseEntity<SubscriptionResponse> changePlan(@PathVariable Long id, @RequestBody @Valid ChangePlanRequest request) {
        return ResponseEntity.ok(subscriptionService.changePlan(id, request));
    }

    @PostMapping("/{id}/cancel")
    public ResponseEntity<SubscriptionResponse> cancel(@PathVariable Long id) {
        return ResponseEntity.ok(subscriptionService.cancelSubscription(id));
    }

    @GetMapping("/{id}")
    public ResponseEntity<SubscriptionResponse> get(@PathVariable Long id) {
        return ResponseEntity.ok(subscriptionService.getSubscription(id));
    }

    @GetMapping
    public ResponseEntity<List<SubscriptionResponse>> listByCustomer(@RequestParam String customerId) {
        return ResponseEntity.ok(subscriptionService.listByCustomer(customerId));
    }
}
