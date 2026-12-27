package com.manager.payments.application.port.in.subscriptions;

import com.manager.payments.model.subscriptions.Subscription;
import jakarta.annotation.Nullable;

import java.time.LocalDate;
import java.util.UUID;

public interface SubscribePlayerToPaymentUseCase {

    Subscription subscribe(UUID playerId, UUID paymentId, @Nullable LocalDate endDate);

    void unsubscribe(UUID playerId, UUID paymentId);
}
