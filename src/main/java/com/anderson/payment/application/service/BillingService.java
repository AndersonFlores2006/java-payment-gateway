package com.anderson.payment.application.service;

import com.anderson.payment.domain.model.Invoice;
import com.anderson.payment.domain.model.InvoiceStatus;
import com.anderson.payment.domain.model.Subscription;
import com.anderson.payment.domain.repository.InvoiceRepository;
import com.anderson.payment.infrastructure.pdf.InvoicePdfGenerator;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.Instant;
import java.time.temporal.ChronoUnit;

@Service
@RequiredArgsConstructor
@Slf4j
public class BillingService {

    private final InvoiceRepository invoiceRepository;
    private final InvoicePdfGenerator pdfGenerator;

    @Transactional
    public Invoice generateInvoice(Subscription subscription, BigDecimal amount, String description) {
        Invoice invoice = Invoice.builder()
                .subscriptionId(subscription.getId())
                .customerId(subscription.getCustomerId())
                .amount(amount)
                .currency(subscription.getPlan().getCurrency())
                .status(InvoiceStatus.PENDING)
                .description(description)
                .dueDate(Instant.now().plus(7, ChronoUnit.DAYS))
                .build();

        Invoice saved = invoiceRepository.save(invoice);
        try {
            byte[] pdf = pdfGenerator.generate(saved, subscription);
            String pdfPath = "/tmp/invoice-" + saved.getId() + ".pdf"; // demo path
            // In real app upload to GCS/S3 and set pdfUrl
            saved.setPdfUrl(pdfPath);
            saved = invoiceRepository.save(saved);
        } catch (Exception e) {
            log.error("Failed to generate PDF for invoice {}", saved.getId(), e);
        }
        return saved;
    }

    public BigDecimal calculateUnusedAmount(Subscription subscription) {
        if (subscription.getCurrentPeriodStart() == null || subscription.getCurrentPeriodEnd() == null) {
            return BigDecimal.ZERO;
        }
        long totalDays = ChronoUnit.DAYS.between(
                subscription.getCurrentPeriodStart(), subscription.getCurrentPeriodEnd());
        long usedDays = ChronoUnit.DAYS.between(
                subscription.getCurrentPeriodStart(), Instant.now());
        if (totalDays <= 0 || usedDays < 0) return BigDecimal.ZERO;

        long remainingDays = totalDays - usedDays;
        BigDecimal dailyRate = subscription.getPlan().getPrice()
                .divide(BigDecimal.valueOf(totalDays), 10, RoundingMode.HALF_UP);
        return dailyRate.multiply(BigDecimal.valueOf(remainingDays)).setScale(2, RoundingMode.HALF_UP);
    }
}
