package com.manager.payments.model.subscriptions;

import com.manager.payments.model.billing.BillingCycle;
import com.manager.payments.model.exceptions.DisabledPlayerException;
import com.manager.payments.model.exceptions.InvalidSubscriptionEndDateException;
import com.manager.payments.model.exceptions.PaymentExpiredException;
import com.manager.payments.model.payments.Payment;
import com.manager.payments.model.payments.PaymentStatus;
import com.manager.payments.model.players.Player;
import com.manager.payments.model.players.PlayerStatus;
import jakarta.annotation.Nullable;

import java.time.LocalDate;
import java.util.Optional;

public class SubscriptionFactory {

    private SubscriptionFactory() {
    }

    public static Subscription build(Player player, Payment payment, @Nullable LocalDate endDate) {
        if (player.status() == PlayerStatus.DISABLED) {
            throw new DisabledPlayerException();
        }

        if (payment.status() == PaymentStatus.EXPIRED) {
            throw new PaymentExpiredException();
        }

        LocalDate startDate = LocalDate.now();
        validateEndDate(endDate, startDate, payment);

        return Subscription.builder()
                .player(player)
                .payment(payment)
                .status(SubscriptionStatus.ACTIVE)
                .startDate(startDate)
                .endDate(endDate)
                .nextBillingDate(nextBillingDate(payment, startDate, endDate))
                .build();
    }

    @Nullable
    static LocalDate nextBillingDate(Payment payment, LocalDate startDate, @Nullable LocalDate endDate) {
        Optional<BillingCycle> cycle = BillingCycle.of(payment);
        if (cycle.isEmpty()) {
            return null;
        }

        LocalDate nextBillingDate = payment.startDate().isAfter(startDate) ? payment.startDate() :
                cycle.get().nextPeriodStart(startDate);
        LocalDate lastBillableDate = endDate != null ? endDate : payment.endDate();
        return lastBillableDate != null && nextBillingDate.isAfter(lastBillableDate) ? null : nextBillingDate;
    }

    private static void validateEndDate(@Nullable LocalDate endDate, LocalDate startDate, Payment payment) {
        if (endDate == null) {
            return;
        }

        if (endDate.isBefore(startDate)) {
            throw InvalidSubscriptionEndDateException.beforeStartDate(endDate, startDate);
        }

        if (payment.endDate() != null && endDate.isAfter(payment.endDate())) {
            throw InvalidSubscriptionEndDateException.afterPaymentEndDate(endDate, payment.endDate());
        }
    }
}
