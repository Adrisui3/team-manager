package com.manager.payments.application.port.in.subscriptions;

import com.manager.payments.model.subscriptions.Subscription;

import java.util.UUID;

public interface FindSubscriptionUseCase {

    Subscription findById(UUID subscriptionId);

}
