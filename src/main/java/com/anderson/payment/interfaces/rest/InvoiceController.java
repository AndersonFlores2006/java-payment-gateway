package com.anderson.payment.interfaces.rest;

import com.anderson.payment.application.dto.InvoiceResponse;
import com.anderson.payment.domain.model.Invoice;
import com.anderson.payment.domain.repository.InvoiceRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/invoices")
@RequiredArgsConstructor
public class InvoiceController {

    private final InvoiceRepository invoiceRepository;

    @GetMapping("/subscription/{subscriptionId}")
    public ResponseEntity<List<InvoiceResponse>> bySubscription(@PathVariable Long subscriptionId) {
        List<InvoiceResponse> list = invoiceRepository.findBySubscriptionId(subscriptionId).stream()
                .map(this::toResponse)
                .toList();
        return ResponseEntity.ok(list);
    }

    @GetMapping("/customer/{customerId}")
    public ResponseEntity<List<InvoiceResponse>> byCustomer(@PathVariable String customerId) {
        List<InvoiceResponse> list = invoiceRepository.findByCustomerId(customerId).stream()
                .map(this::toResponse)
                .toList();
        return ResponseEntity.ok(list);
    }

    private InvoiceResponse toResponse(Invoice i) {
        return new InvoiceResponse(
                i.getId(), i.getSubscriptionId(), i.getCustomerId(),
                i.getAmount(), i.getCurrency(), i.getStatus(),
                i.getDescription(), i.getPdfUrl(), i.getDueDate(), i.getCreatedAt()
        );
    }
}
