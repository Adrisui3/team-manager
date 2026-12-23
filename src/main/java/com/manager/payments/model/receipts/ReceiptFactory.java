package com.manager.payments.model.receipts;

import com.manager.payments.model.billing.BillingCycleCalculator;
import com.manager.payments.model.payments.Periodicity;
import com.manager.payments.model.subscriptions.Subscription;
import com.manager.payments.model.payments.Payment;
import jakarta.annotation.Nullable;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.temporal.ChronoUnit;

public class ReceiptFactory {

    private static final int RECEIPT_EXPIRATION_DAYS = 15;
    private static final DateTimeFormatter PERIOD_FORMAT = DateTimeFormatter.ofPattern("MMuuuu");

    private ReceiptFactory() {
    }

    public static Receipt buildFromPeriodStart(Subscription subscription, LocalDate billingDate, LocalDate issuedDate){
        LocalDate periodStart = BillingCycleCalculator.periodStart(subscription.payment(), billingDate);
        return buildForProratedRecurrentPayment(subscription, periodStart, periodStart, issuedDate);
    }

    public static Receipt buildFromCurrentDate(Subscription subscription, LocalDate firstBilledDay, LocalDate issuedDate){
        LocalDate periodStart = BillingCycleCalculator.periodStart(subscription.payment(), firstBilledDay);
        return buildForProratedRecurrentPayment(subscription, periodStart, firstBilledDay, issuedDate);
    }

    private static Receipt buildForProratedRecurrentPayment(Subscription subscription, @Nullable LocalDate periodStart,
                                                            LocalDate firstBilledDay, LocalDate issuedDate) {
        LocalDate periodEnd = subscription.payment().periodicity() == Periodicity.ONCE ? null :
                subscription.nextBillingDate().minusDays(1);
        return Receipt.builder()
                .code(buildCode(subscription.player().personalId(), subscription.payment().code(), periodStart))
                .amount(prorateAmount(subscription, firstBilledDay, periodStart, periodEnd))
                .issuedDate(issuedDate)
                .expiryDate(issuedDate.plusDays(RECEIPT_EXPIRATION_DAYS))
                .periodStartDate(periodStart)
                .periodEndDate(periodEnd)
                .status(ReceiptStatus.PENDING)
                .player(subscription.player())
                .payment(subscription.payment())
                .build();
    }

    private static BigDecimal prorateAmount(Subscription subscription, LocalDate firstBilledDay,
                                            LocalDate periodStart, LocalDate periodEnd) {
        if (subscription.payment().periodicity() == Periodicity.ONCE){
            return subscription.payment().amount();
        }

        Payment payment = subscription.payment();
        LocalDate lastBilledDay = subscription.endDate().isBefore(periodEnd) ? subscription.endDate() : periodEnd;

        long billedDays = ChronoUnit.DAYS.between(firstBilledDay, lastBilledDay) + 1;
        long daysInPeriod = ChronoUnit.DAYS.between(periodStart, periodEnd) + 1;
        return payment.amount().multiply(BigDecimal.valueOf(billedDays))
                .divide(BigDecimal.valueOf(daysInPeriod), 2, RoundingMode.HALF_UP);
    }

    private static String buildCode(String playerPersonalId, String paymentCode, @Nullable LocalDate periodStart) {
        String suffix = periodStart == null ? ReceiptCodeSuffix.generate() : periodStart.format(PERIOD_FORMAT);
        return String.join("-", playerPersonalId, paymentCode, suffix);
    }
}
