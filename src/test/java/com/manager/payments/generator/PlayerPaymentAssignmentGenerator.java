package com.manager.payments.generator;

import com.manager.payments.model.assignments.PlayerPaymentAssignment;
import com.manager.payments.model.payments.Payment;
import com.manager.payments.model.players.Player;

import java.util.UUID;

public final class PlayerPaymentAssignmentGenerator {

    private final PlayerPaymentAssignment.PlayerPaymentAssignmentBuilder builder;

    private PlayerPaymentAssignmentGenerator() {
        this.builder = PlayerPaymentAssignment.builder();
    }

    public static PlayerPaymentAssignmentGenerator playerPaymentAssignment() {
        PlayerPaymentAssignmentGenerator generator = new PlayerPaymentAssignmentGenerator();
        generator.id(UUID.randomUUID());
        generator.player(PlayerGenerator.player().build());
        generator.payment(PaymentGenerator.payment().build());
        return generator;
    }

    public PlayerPaymentAssignmentGenerator id(UUID id) {
        builder.id(id);
        return this;
    }

    public PlayerPaymentAssignmentGenerator player(Player player) {
        builder.player(player);
        return this;
    }

    public PlayerPaymentAssignmentGenerator payment(Payment payment) {
        builder.payment(payment);
        return this;
    }

    public PlayerPaymentAssignment build() {
        return builder.build();
    }
}
