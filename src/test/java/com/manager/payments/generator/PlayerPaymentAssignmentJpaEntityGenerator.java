package com.manager.payments.generator;

import com.manager.payments.adapter.out.persistence.assignments.PlayerPaymentAssignmentJpaEntity;
import com.manager.payments.adapter.out.persistence.payments.PaymentJpaEntity;
import com.manager.payments.adapter.out.persistence.players.PlayerJpaEntity;

import java.util.UUID;

public final class PlayerPaymentAssignmentJpaEntityGenerator {

    private final PlayerPaymentAssignmentJpaEntity entity;

    private PlayerPaymentAssignmentJpaEntityGenerator() {
        this.entity = new PlayerPaymentAssignmentJpaEntity();
    }

    public static PlayerPaymentAssignmentJpaEntityGenerator playerPaymentAssignmentJpaEntity() {
        PlayerPaymentAssignmentJpaEntityGenerator generator = new PlayerPaymentAssignmentJpaEntityGenerator();
        generator.id(UUID.randomUUID());
        generator.player(PlayerJpaEntityGenerator.playerJpaEntity().build());
        generator.payment(PaymentJpaEntityGenerator.paymentJpaEntity().build());
        return generator;
    }

    public PlayerPaymentAssignmentJpaEntityGenerator id(UUID id) {
        entity.setId(id);
        return this;
    }

    public PlayerPaymentAssignmentJpaEntityGenerator player(PlayerJpaEntity player) {
        entity.setPlayer(player);
        return this;
    }

    public PlayerPaymentAssignmentJpaEntityGenerator payment(PaymentJpaEntity payment) {
        entity.setPayment(payment);
        return this;
    }

    public PlayerPaymentAssignmentJpaEntity build() {
        return entity;
    }
}
