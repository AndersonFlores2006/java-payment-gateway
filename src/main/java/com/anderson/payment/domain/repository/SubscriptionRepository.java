package com.anderson.payment.domain.repository;

import com.anderson.payment.domain.model.Subscription;
import com.anderson.payment.domain.model.SubscriptionStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface SubscriptionRepository extends JpaRepository<Subscription, Long> {
    Optional<Subscription> findByCustomerIdAndStatusIn(String customerId, List<SubscriptionStatus> statuses);
    List<Subscription> findByCustomerId(String customerId);
    List<Subscription> findAllByStatus(SubscriptionStatus status);
}
