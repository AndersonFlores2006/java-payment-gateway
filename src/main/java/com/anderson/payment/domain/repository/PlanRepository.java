package com.anderson.payment.domain.repository;

import com.anderson.payment.domain.model.Plan;
import com.anderson.payment.domain.model.PlanType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface PlanRepository extends JpaRepository<Plan, Long> {
    Optional<Plan> findByName(PlanType name);
}
