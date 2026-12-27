package com.manager.payments.generator;

import com.manager.payments.model.subscriptions.Subscription;
import com.manager.payments.model.payments.Payment;
import com.manager.payments.model.players.Player;
import com.manager.payments.model.subscriptions.SubscriptionStatus;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.UUID;

public final class SubscriptionGenerator {

    private final Subscription.SubscriptionBuilder builder;

    private SubscriptionGenerator() {
        this.builder = Subscription.builder();
    }

    public static SubscriptionGenerator subscription() {
        SubscriptionGenerator generator = new SubscriptionGenerator();
        generator.id(UUID.randomUUID());
        generator.player(PlayerGenerator.player().build());
        generator.payment(PaymentGenerator.payment().endDate(LocalDate.of(2026, 6, 30)).build());
        generator.status(SubscriptionStatus.ACTIVE);
        generator.startDate(LocalDate.of(2025, 9, 1));
        generator.endDate(LocalDate.of(2026, 6, 30));
        generator.nextBillingDate(LocalDate.of(2025, 10, 1));
        return generator;
    }

    public SubscriptionGenerator id(UUID id) {
        builder.id(id);
        return this;
    }

    public SubscriptionGenerator player(Player player) {
        builder.player(player);
        return this;
    }

    public SubscriptionGenerator payment(Payment payment) {
        builder.payment(payment);
        return this;
    }

    public SubscriptionGenerator status(SubscriptionStatus status) {
        builder.status(status);
        return this;
    }

    public SubscriptionGenerator startDate(LocalDate startDate) {
        builder.startDate(startDate);
        return this;
    }

    public SubscriptionGenerator endDate(LocalDate endDate) {
        builder.endDate(endDate);
        return this;
    }

    public SubscriptionGenerator nextBillingDate(LocalDate nextBillingDate) {
        builder.nextBillingDate(nextBillingDate);
        return this;
    }

    public SubscriptionGenerator createdAt(LocalDateTime createdAt) {
        builder.createdAt(createdAt);
        return this;
    }

    public SubscriptionGenerator updatedAt(LocalDateTime updatedAt) {
        builder.updatedAt(updatedAt);
        return this;
    }

    public SubscriptionGenerator version(Long version) {
        builder.version(version);
        return this;
    }

    public Subscription build() {
        return builder.build();
    }
}
