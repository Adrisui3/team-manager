package com.manager.payments.model.subscriptions;

import com.manager.payments.model.payments.Payment;
import com.manager.payments.model.players.Player;
import lombok.Builder;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.UUID;

@Builder(toBuilder = true)
public record Subscription(UUID id, Player player, Payment payment, SubscriptionStatus status, LocalDate startDate,
                           LocalDate endDate, LocalDate nextBillingDate, LocalDateTime updatedAt,
                           LocalDateTime createdAt) {
}
