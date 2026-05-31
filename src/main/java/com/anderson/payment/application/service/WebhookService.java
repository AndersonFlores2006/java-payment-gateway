package com.anderson.payment.application.service;

import com.anderson.payment.domain.model.IdempotencyKey;
import com.anderson.payment.domain.repository.IdempotencyKeyRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.Optional;

@Service
@RequiredArgsConstructor
@Slf4j
public class WebhookService {

    private final IdempotencyKeyRepository idempotencyKeyRepository;

    @Transactional
    public boolean processIfNotDuplicate(String idempotencyKey, Runnable processor) {
        Optional<IdempotencyKey> existing = idempotencyKeyRepository.findById(idempotencyKey);
        if (existing.isPresent()) {
            log.info("Duplicate webhook idempotency key: {}", idempotencyKey);
            return false;
        }

        processor.run();

        IdempotencyKey key = IdempotencyKey.builder()
                .key(idempotencyKey)
                .processedAt(Instant.now())
                .build();
        idempotencyKeyRepository.save(key);
        return true;
    }

    @Transactional(readOnly = true)
    public Optional<IdempotencyKey> findByKey(String key) {
        return idempotencyKeyRepository.findById(key);
    }
}
