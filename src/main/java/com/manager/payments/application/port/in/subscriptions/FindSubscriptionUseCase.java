package com.manager.payments.application.port.in.subscriptions;

import com.manager.payments.model.subscriptions.Subscription;
import com.manager.payments.model.subscriptions.SubscriptionStatus;
import jakarta.annotation.Nullable;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.util.UUID;

public interface FindSubscriptionUseCase {

    Subscription findById(UUID subscriptionId);

    Page<Subscription> findByPlayerIdAndStatus(UUID playerId, @Nullable SubscriptionStatus status, Pageable pageable);

}
