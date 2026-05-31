package com.anderson.payment.interfaces.rest;

import com.anderson.payment.application.dto.PlanResponse;
import com.anderson.payment.domain.repository.PlanRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/plans")
@RequiredArgsConstructor
public class PlanController {

    private final PlanRepository planRepository;

    @GetMapping
    public ResponseEntity<List<PlanResponse>> list() {
        List<PlanResponse> plans = planRepository.findAll().stream()
                .map(p -> new PlanResponse(
                        p.getId(),
                        p.getName().name(),
                        p.getPrice(),
                        p.getCurrency().name(),
                        p.getInterval().name(),
                        p.getTrialDays(),
                        p.getCreatedAt()
                )).toList();
        return ResponseEntity.ok(plans);
    }
}
