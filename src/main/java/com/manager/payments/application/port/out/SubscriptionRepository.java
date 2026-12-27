package com.manager.payments.application.port.out;

import com.manager.payments.model.subscriptions.Subscription;
import com.manager.payments.model.payments.Payment;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface SubscriptionRepository {

    Subscription save(Subscription subscription);

    Optional<Subscription> findById(UUID subscriptionId);

    boolean existsActiveByPlayerIdAndPaymentId(UUID playerId, UUID paymentId);

    List<Subscription> findAllForBilling(LocalDate date);

    Optional<Subscription> findActiveByPlayerIdAndPaymentId(UUID playerId, UUID paymentId);

    List<Subscription> findAllActiveByPlayerId(UUID playerId);

    List<Subscription> findAllActiveByPaymentId(UUID paymentId);

    Page<Payment> findAllPaymentsByPlayerId(UUID playerId, Pageable pageable);
}
