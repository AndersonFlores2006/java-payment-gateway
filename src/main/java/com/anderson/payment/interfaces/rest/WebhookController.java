package com.anderson.payment.interfaces.rest;

import com.anderson.payment.application.service.WebhookService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/webhooks")
@RequiredArgsConstructor
@Slf4j
public class WebhookController {

    private final WebhookService webhookService;

    @PostMapping("/generic")
    public ResponseEntity<Map<String, String>> receiveWebhook(
            @RequestHeader("Idempotency-Key") String idempotencyKey,
            @RequestBody Map<String, Object> payload) {

        boolean processed = webhookService.processIfNotDuplicate(idempotencyKey, () -> {
            log.info("Processing webhook payload: {}", payload);
            // Here you would process the actual event (payment succeeded, etc.)
        });

        if (processed) {
            return ResponseEntity.ok(Map.of("status", "processed"));
        } else {
            return ResponseEntity.ok(Map.of("status", "already processed"));
        }
    }
}
