package com.manager.payments.application.service.subscriptions;

import com.manager.payments.application.port.in.subscriptions.FindSubscriptionUseCase;
import com.manager.payments.application.port.out.SubscriptionRepository;
import com.manager.payments.model.exceptions.SubscriptionNotFoundException;
import com.manager.payments.model.subscriptions.Subscription;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;

@Service
@Transactional
@RequiredArgsConstructor
public class FindSubscriptionService implements FindSubscriptionUseCase {

    private final SubscriptionRepository repository;

    @Override
    public Subscription findById(UUID subscriptionId) {
        return repository.findById(subscriptionId).orElseThrow(() -> SubscriptionNotFoundException.byId(subscriptionId));
    }
}
