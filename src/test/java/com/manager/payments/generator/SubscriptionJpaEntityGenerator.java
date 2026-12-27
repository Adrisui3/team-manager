package com.manager.payments.generator;

import com.manager.payments.adapter.out.persistence.subscriptions.SubscriptionJpaEntity;
import com.manager.payments.adapter.out.persistence.payments.PaymentJpaEntity;
import com.manager.payments.adapter.out.persistence.players.PlayerJpaEntity;
import com.manager.payments.model.subscriptions.SubscriptionStatus;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.UUID;

public final class SubscriptionJpaEntityGenerator {

    private final SubscriptionJpaEntity entity;

    private SubscriptionJpaEntityGenerator() {
        this.entity = new SubscriptionJpaEntity();
    }

    public static SubscriptionJpaEntityGenerator subscriptionJpaEntity() {
        SubscriptionJpaEntityGenerator generator = new SubscriptionJpaEntityGenerator();
        generator.id(UUID.randomUUID());
        generator.player(PlayerJpaEntityGenerator.playerJpaEntity().build());
        generator.payment(PaymentJpaEntityGenerator.paymentJpaEntity().endDate(LocalDate.of(2026, 6, 30)).build());
        generator.status(SubscriptionStatus.ACTIVE);
        generator.startDate(LocalDate.of(2025, 9, 1));
        generator.endDate(LocalDate.of(2026, 6, 30));
        generator.nextBillingDate(LocalDate.of(2025, 10, 1));
        return generator;
    }

    public SubscriptionJpaEntityGenerator id(UUID id) {
        entity.setId(id);
        return this;
    }

    public SubscriptionJpaEntityGenerator player(PlayerJpaEntity player) {
        entity.setPlayer(player);
        return this;
    }

    public SubscriptionJpaEntityGenerator payment(PaymentJpaEntity payment) {
        entity.setPayment(payment);
        return this;
    }

    public SubscriptionJpaEntityGenerator status(SubscriptionStatus status) {
        entity.setStatus(status);
        return this;
    }

    public SubscriptionJpaEntityGenerator startDate(LocalDate startDate) {
        entity.setStartDate(startDate);
        return this;
    }

    public SubscriptionJpaEntityGenerator endDate(LocalDate endDate) {
        entity.setEndDate(endDate);
        return this;
    }

    public SubscriptionJpaEntityGenerator nextBillingDate(LocalDate nextBillingDate) {
        entity.setNextBillingDate(nextBillingDate);
        return this;
    }

    public SubscriptionJpaEntityGenerator createdAt(LocalDateTime createdAt) {
        entity.setCreatedAt(createdAt);
        return this;
    }

    public SubscriptionJpaEntityGenerator updatedAt(LocalDateTime updatedAt) {
        entity.setUpdatedAt(updatedAt);
        return this;
    }

    public SubscriptionJpaEntityGenerator version(Long version) {
        entity.setVersion(version);
        return this;
    }

    public SubscriptionJpaEntity build() {
        return entity;
    }
}
