package com.manager.payments.application.service.subscriptions;

import com.manager.payments.application.port.in.subscriptions.CancelSubscriptionUseCase;
import com.manager.payments.application.port.out.SubscriptionRepository;
import com.manager.payments.model.exceptions.SubscriptionNotFoundException;
import com.manager.payments.model.subscriptions.Subscription;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Clock;
import java.time.LocalDate;
import java.util.UUID;


@Service
@Transactional
@RequiredArgsConstructor
public class CancelSubscriptionService implements CancelSubscriptionUseCase {

    private final SubscriptionRepository repository;
    private final Clock clock;

    @Override
    public Subscription cancel(UUID subscriptionId) {
        Subscription subscription = repository.findById(subscriptionId).orElseThrow(() -> SubscriptionNotFoundException.byId(subscriptionId));
        return repository.save(subscription.cancel(LocalDate.now(clock)));
    }
}
