package com.anderson.payment.interfaces.rest;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

@RestController
public class InfoController {

    @GetMapping("/info")
    public ResponseEntity<Map<String, Object>> getApiInfo() {
        Map<String, Object> info = new LinkedHashMap<>();
        info.put("name", "java-payment-gateway");
        info.put("version", "1.0.0");
        info.put("description", "Billing & Subscription Gateway API");

        List<Map<String, Object>> endpoints = List.of(
            Map.of(
                "method", "POST", "path", "/auth/token", "auth", false,
                "summary", "Generate JWT token for a given username",
                "params", List.of(Map.of("name", "username", "in", "query", "required", true, "type", "string"))
            ),
            Map.of(
                "method", "GET", "path", "/plans", "auth", false,
                "summary", "List all available subscription plans",
                "params", List.of()
            ),
            Map.of(
                "method", "POST", "path", "/subscriptions", "auth", true,
                "summary", "Create a new subscription",
                "body", Map.of("customerId", "string", "planId", "integer")
            ),
            Map.of(
                "method", "GET", "path", "/subscriptions", "auth", true,
                "summary", "List subscriptions by customer",
                "params", List.of(Map.of("name", "customerId", "in", "query", "required", true, "type", "string"))
            ),
            Map.of(
                "method", "GET", "path", "/subscriptions/{id}", "auth", true,
                "summary", "Get subscription by ID",
                "params", List.of(Map.of("name", "id", "in", "path", "required", true, "type", "string"))
            ),
            Map.of(
                "method", "POST", "path", "/subscriptions/{id}/change-plan", "auth", true,
                "summary", "Change plan of a subscription",
                "params", List.of(Map.of("name", "id", "in", "path", "required", true, "type", "string")),
                "body", Map.of("newPlanId", "integer")
            ),
            Map.of(
                "method", "POST", "path", "/subscriptions/{id}/cancel", "auth", true,
                "summary", "Cancel a subscription",
                "params", List.of(Map.of("name", "id", "in", "path", "required", true, "type", "string"))
            ),
            Map.of(
                "method", "GET", "path", "/invoices/subscription/{subscriptionId}", "auth", true,
                "summary", "List invoices by subscription ID",
                "params", List.of(Map.of("name", "subscriptionId", "in", "path", "required", true, "type", "string"))
            ),
            Map.of(
                "method", "GET", "path", "/invoices/customer/{customerId}", "auth", true,
                "summary", "List invoices by customer ID",
                "params", List.of(Map.of("name", "customerId", "in", "path", "required", true, "type", "string"))
            ),
            Map.of(
                "method", "POST", "path", "/webhooks/generic", "auth", false,
                "summary", "Receive generic webhook (uses API key or signature)",
                "body", "any JSON payload"
            )
        );

        info.put("baseUrl", "/api/v1");
        info.put("authentication", Map.of(
            "tokenEndpoint", "POST /api/v1/auth/token?username=<email>",
            "header", "Authorization: Bearer <token>",
            "webhookAuth", "X-Webhook-Signature header or X-API-Key header"
        ));
        info.put("endpoints", endpoints);

        return ResponseEntity.ok(info);
    }
}
