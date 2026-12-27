package com.manager.payments.model.subscriptions;

import com.manager.payments.model.billing.BillingCycleCalculator;
import com.manager.payments.model.exceptions.DisabledPlayerException;
import com.manager.payments.model.exceptions.InvalidSubscriptionEndDateException;
import com.manager.payments.model.exceptions.PaymentExpiredException;
import com.manager.payments.model.exceptions.PaymentInactiveException;
import com.manager.payments.model.payments.Payment;
import com.manager.payments.model.payments.PaymentStatus;
import com.manager.payments.model.payments.Periodicity;
import com.manager.payments.model.players.Player;
import com.manager.payments.model.players.PlayerStatus;
import jakarta.annotation.Nullable;

import java.time.LocalDate;

public class SubscriptionFactory {

    private SubscriptionFactory() {
    }

    public static Subscription build(Player player, Payment payment, LocalDate currentDate, @Nullable LocalDate endDate) {
        if (player.status() == PlayerStatus.DISABLED) {
            throw new DisabledPlayerException();
        }

        if (payment.status() == PaymentStatus.EXPIRED || hasEnded(payment, currentDate)) {
            throw new PaymentExpiredException();
        }

        if (payment.status() == PaymentStatus.INACTIVE) {
            throw new PaymentInactiveException();
        }

        LocalDate startDate = startDate(payment, currentDate);
        validateEndDate(startDate, endDate);

        LocalDate effectiveEndDate = effectiveEndDate(payment, endDate);
        LocalDate nextBillingDate = startDate.isAfter(currentDate)
                ? startDate
                : BillingCycleCalculator.nextBillingDate(payment, startDate);
        SubscriptionStatus status = payment.periodicity() == Periodicity.ONCE || nextBillingDate.isAfter(effectiveEndDate)
                ? SubscriptionStatus.ENDED : SubscriptionStatus.ACTIVE;
        return Subscription.builder()
                .player(player)
                .payment(payment)
                .status(status)
                .startDate(startDate)
                .endDate(effectiveEndDate)
                .nextBillingDate(nextBillingDate)
                .build();
    }

    private static boolean hasEnded(Payment payment, LocalDate currentDate) {
        return payment.periodicity() != Periodicity.ONCE && payment.endDate().isBefore(currentDate);
    }

    private static LocalDate startDate(Payment payment, LocalDate currentDate) {
        if (payment.periodicity() != Periodicity.ONCE && payment.startDate().isAfter(currentDate)) {
            return payment.startDate();
        }

        return currentDate;
    }

    @Nullable
    private static LocalDate effectiveEndDate(Payment payment, @Nullable LocalDate endDate) {
        if (payment.periodicity() == Periodicity.ONCE) {
            return null;
        }

        if (endDate == null || endDate.isAfter(payment.endDate())) {
            return payment.endDate();
        }

        return endDate;
    }

    private static void validateEndDate(LocalDate startDate, @Nullable LocalDate endDate) {
        if (endDate == null) {
            return;
        }

        if (endDate.isBefore(startDate)) {
            throw InvalidSubscriptionEndDateException.beforeStartDate(endDate, startDate);
        }
    }
}
