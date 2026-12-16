package com.manager.payments.adapter.out.persistence.subscriptions;

import com.manager.payments.application.port.out.SubscriptionRepository;
import com.manager.payments.model.subscriptions.Subscription;
import com.manager.payments.model.payments.Payment;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

@Repository
@RequiredArgsConstructor
public class SubscriptionRepositoryAdapter implements SubscriptionRepository {

    private final SubscriptionMapper mapper;
    private final SubscriptionJpaRepository repository;

    @Override
    public Subscription save(Subscription subscription) {
        SubscriptionJpaEntity subscriptionJpaEntity =
                mapper.toSubscriptionJpaEntity(subscription);

        SubscriptionJpaEntity savedEntity =
                repository.save(subscriptionJpaEntity);
        return mapper.toSubscription(savedEntity);
    }

    @Override
    public boolean existsByPlayerIdAndPaymentId(UUID playerId, UUID paymentId) {
        return repository.existsByPlayer_IdAndPayment_Id(playerId, paymentId);
    }

    @Override
    public List<Subscription> findAllForBilling(LocalDate date) {
        List<SubscriptionJpaEntity> subscriptionJpaEntities = repository.findAllForBilling(date);
        return subscriptionJpaEntities.stream().map(mapper::toSubscription).toList();
    }

    @Override
    public void deleteByPlayerIdAndPaymentId(UUID playerId, UUID paymentId) {
        repository.deleteByPlayer_IdAndPayment_Id(playerId, paymentId);
    }

    @Override
    public Page<Payment> findAllPaymentsByPlayerId(UUID playerId, Pageable pageable) {
        Page<SubscriptionJpaEntity> subscriptions = repository.findAllByPlayer_Id(playerId, pageable);
        return subscriptions.map(subscription -> mapper.toSubscription(subscription).payment());
    }
}
