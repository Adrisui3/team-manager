package com.manager.payments.model.billing;

import com.manager.payments.model.payments.Payment;

import java.time.LocalDate;
import java.time.Month;
import java.time.YearMonth;
import java.util.Optional;

public record BillingCycle(int months, Month anchor) {

    public static Optional<BillingCycle> of(Payment payment) {
        return switch (payment.periodicity()) {
            case MONTHLY -> Optional.of(new BillingCycle(1, Month.JANUARY));
            case QUARTERLY -> Optional.of(new BillingCycle(3, payment.startDate().getMonth()));
            case ONCE -> Optional.empty();
        };
    }

    public LocalDate periodStart(LocalDate date) {
        int monthsIntoPeriod = Math.floorMod(date.getMonthValue() - anchor.getValue(), months);
        return YearMonth.from(date).minusMonths(monthsIntoPeriod).atDay(1);
    }

    public LocalDate nextPeriodStart(LocalDate date) {
        return periodStart(date).plusMonths(months);
    }
}
