package com.manager.payments.application.port.out;

import com.manager.payments.model.subscriptions.Subscription;
import com.manager.payments.model.payments.Payment;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

public interface SubscriptionRepository {

    Subscription save(Subscription subscription);

    boolean existsByPlayerIdAndPaymentId(UUID playerId, UUID paymentId);

    List<Subscription> findAllForBilling(LocalDate date);

    void deleteByPlayerIdAndPaymentId(UUID playerId, UUID paymentId);

    Page<Payment> findAllPaymentsByPlayerId(UUID playerId, Pageable pageable);
}
