package com.manager.payments.adapter.out.persistence.subscriptions;

import com.manager.payments.adapter.in.rest.dto.models.SubscriptionDto;
import com.manager.payments.adapter.out.persistence.payments.PaymentMapper;
import com.manager.payments.adapter.out.persistence.players.PlayerMapper;
import com.manager.payments.model.subscriptions.Subscription;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class SubscriptionMapper {

    private final PlayerMapper playerMapper;
    private final PaymentMapper paymentMapper;

    public Subscription toSubscription(SubscriptionJpaEntity entity) {
        if (entity == null) {
            return null;
        }

        return Subscription.builder()
                .id(entity.getId())
                .player(playerMapper.toPlayer(entity.getPlayer()))
                .payment(paymentMapper.toPayment(entity.getPayment()))
                .status(entity.getStatus())
                .startDate(entity.getStartDate())
                .endDate(entity.getEndDate())
                .nextBillingDate(entity.getNextBillingDate())
                .updatedAt(entity.getUpdatedAt())
                .createdAt(entity.getCreatedAt())
                .version(entity.getVersion())
                .build();
    }

    public SubscriptionJpaEntity toSubscriptionJpaEntity(Subscription subscription) {
        if (subscription == null) {
            return null;
        }

        SubscriptionJpaEntity entity = new SubscriptionJpaEntity();

        entity.setVersion(subscription.version());
        entity.setId(subscription.id());
        entity.setPlayer(playerMapper.toPlayerJpaEntity(subscription.player()));
        entity.setPayment(paymentMapper.toPaymentJpaEntity(subscription.payment()));
        entity.setStatus(subscription.status());
        entity.setStartDate(subscription.startDate());
        entity.setEndDate(subscription.endDate());
        entity.setNextBillingDate(subscription.nextBillingDate());
        entity.setCreatedAt(subscription.createdAt());
        entity.setUpdatedAt(subscription.updatedAt());
        return entity;
    }

    public SubscriptionDto toSubscriptionDto(Subscription subscription) {
        if (subscription == null) {
            return null;
        }

        return new SubscriptionDto(
                subscription.id(),
                playerMapper.toPlayerDto(subscription.player()),
                paymentMapper.toPaymentDto(subscription.payment()),
                subscription.status(),
                subscription.startDate(),
                subscription.endDate(),
                subscription.nextBillingDate()
        );
    }
}
