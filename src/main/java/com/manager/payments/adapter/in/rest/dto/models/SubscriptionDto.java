package com.manager.payments.adapter.in.rest.dto.models;

import com.manager.payments.model.subscriptions.SubscriptionStatus;

import java.time.LocalDate;
import java.util.UUID;

public record SubscriptionDto(UUID id, PlayerDto player, PaymentDto payment, SubscriptionStatus status,
                              LocalDate startDate, LocalDate endDate, LocalDate nextBillingDate) {
}
