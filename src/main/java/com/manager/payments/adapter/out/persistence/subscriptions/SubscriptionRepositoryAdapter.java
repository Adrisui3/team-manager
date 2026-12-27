package com.manager.payments.adapter.out.persistence.subscriptions;

import com.manager.payments.adapter.out.persistence.payments.PaymentMapper;
import com.manager.payments.application.port.out.SubscriptionRepository;
import com.manager.payments.model.subscriptions.Subscription;
import com.manager.payments.model.payments.Payment;
import com.manager.payments.model.subscriptions.SubscriptionStatus;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
@RequiredArgsConstructor
public class SubscriptionRepositoryAdapter implements SubscriptionRepository {

    private final SubscriptionMapper mapper;
    private final PaymentMapper paymentMapper;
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
    public Optional<Subscription> findById(UUID subscriptionId) {
        return repository.findById(subscriptionId).map(mapper::toSubscription);
    }

    @Override
    public boolean existsActiveByPlayerIdAndPaymentId(UUID playerId, UUID paymentId) {
        return repository.existsByPlayer_IdAndPayment_IdAndStatus(playerId, paymentId, SubscriptionStatus.ACTIVE);
    }

    @Override
    public List<Subscription> findAllForBilling(LocalDate date) {
        List<SubscriptionJpaEntity> subscriptionJpaEntities = repository.findAllForBilling(date);
        return subscriptionJpaEntities.stream().map(mapper::toSubscription).toList();
    }

    @Override
    public Optional<Subscription> findActiveByPlayerIdAndPaymentId(UUID playerId, UUID paymentId) {
        return repository.findByPlayer_IdAndPayment_IdAndStatus(playerId, paymentId, SubscriptionStatus.ACTIVE)
                .map(mapper::toSubscription);
    }

    @Override
    public List<Subscription> findAllActiveByPlayerId(UUID playerId) {
        return repository.findAllByPlayer_IdAndStatus(playerId, SubscriptionStatus.ACTIVE).stream().map(mapper::toSubscription).toList();
    }

    @Override
    public List<Subscription> findAllActiveByPaymentId(UUID paymentId) {
        return repository.findAllByPayment_IdAndStatus(paymentId, SubscriptionStatus.ACTIVE).stream().map(mapper::toSubscription).toList();
    }

    @Override
    public Page<Payment> findAllPaymentsByPlayerId(UUID playerId, Pageable pageable) {
        return repository.findAllPaymentsByPlayerId(playerId, pageable).map(paymentMapper::toPayment);
    }
}
