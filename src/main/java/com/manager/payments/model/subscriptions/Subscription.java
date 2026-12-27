package com.manager.payments.model.subscriptions;

import com.manager.payments.model.billing.BillingCycleCalculator;
import com.manager.payments.model.exceptions.SubscriptionNotActiveException;
import com.manager.payments.model.payments.Payment;
import com.manager.payments.model.players.Player;
import lombok.Builder;
import org.springframework.cglib.core.Local;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.UUID;

@Builder(toBuilder = true)
public record Subscription(UUID id, Player player, Payment payment, SubscriptionStatus status, LocalDate startDate,
                           LocalDate endDate, LocalDate nextBillingDate, LocalDateTime updatedAt,
                           LocalDateTime createdAt, Long version) {

    public Subscription progressNextBillingDate(LocalDate billingDate){
        LocalDate nextBillingDate = BillingCycleCalculator.nextBillingDate(payment, billingDate);
        SubscriptionStatus newStatus = status;
        if (nextBillingDate.isAfter(endDate)){
            newStatus = SubscriptionStatus.ENDED;
        }

        return toBuilder()
                .nextBillingDate(nextBillingDate)
                .status(newStatus)
                .build();
    }

    public Subscription cancel(LocalDate currentDate){
        if (status != SubscriptionStatus.ACTIVE) {
            throw new SubscriptionNotActiveException(id, status);
        }

        LocalDate cancelledOn = endDate != null && endDate.isBefore(currentDate) ? endDate : currentDate;
        LocalDate newEndDate = cancelledOn.isBefore(startDate) ? startDate : cancelledOn;
        return toBuilder()
                .status(SubscriptionStatus.CANCELLED)
                .endDate(newEndDate)
                .build();
    }

}
