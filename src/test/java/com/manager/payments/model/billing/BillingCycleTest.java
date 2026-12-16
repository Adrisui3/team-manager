package com.manager.payments.model.billing;

import com.manager.payments.generator.PaymentGenerator;
import com.manager.payments.model.payments.Payment;
import com.manager.payments.model.payments.Periodicity;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.ValueSource;

import java.time.LocalDate;

import static org.assertj.core.api.Assertions.assertThat;

class BillingCycleTest {

    @ParameterizedTest
    @CsvSource({
            "2026-05-15, 2026-05-01, 2026-06-01",
            "2026-05-01, 2026-05-01, 2026-06-01",
            "2026-05-31, 2026-05-01, 2026-06-01",
            "2026-12-15, 2026-12-01, 2027-01-01"
    })
    void shouldAlignMonthlyPeriodsToCalendarMonths(LocalDate date, LocalDate periodStart, LocalDate nextPeriodStart) {
        BillingCycle cycle = BillingCycle.of(payment(Periodicity.MONTHLY, LocalDate.of(2025, 9, 1))).orElseThrow();

        assertThat(cycle.periodStart(date)).isEqualTo(periodStart);
        assertThat(cycle.nextPeriodStart(date)).isEqualTo(nextPeriodStart);
    }

    @ParameterizedTest
    @CsvSource({
            "2026-09-01, 2026-09-01, 2026-09-01, 2026-12-01",
            "2026-09-01, 2026-09-15, 2026-09-01, 2026-12-01",
            "2026-09-01, 2026-11-30, 2026-09-01, 2026-12-01",
            "2026-09-01, 2026-12-01, 2026-12-01, 2027-03-01",
            "2026-09-01, 2027-01-10, 2026-12-01, 2027-03-01",
            "2026-09-01, 2027-06-30, 2027-06-01, 2027-09-01",
            "2026-09-15, 2026-10-20, 2026-09-01, 2026-12-01",
            "2026-01-01, 2026-05-15, 2026-04-01, 2026-07-01"
    })
    void shouldAlignQuarterlyPeriodsToPaymentStartMonth(LocalDate paymentStart, LocalDate date, LocalDate periodStart,
                                                        LocalDate nextPeriodStart) {
        BillingCycle cycle = BillingCycle.of(payment(Periodicity.QUARTERLY, paymentStart)).orElseThrow();

        assertThat(cycle.periodStart(date)).isEqualTo(periodStart);
        assertThat(cycle.nextPeriodStart(date)).isEqualTo(nextPeriodStart);
    }

    @Test
    void shouldNotHaveCycleForUniquePayment() {
        assertThat(BillingCycle.of(payment(Periodicity.ONCE, null))).isEmpty();
    }

    @ParameterizedTest
    @ValueSource(strings = {"2026-09-15", "2026-11-30", "2026-12-01", "2027-01-10", "2027-06-30"})
    void shouldMatchReceiptBillingPeriods(LocalDate date) {
        Payment payment = payment(Periodicity.QUARTERLY, LocalDate.of(2026, 9, 1));

        BillingPeriod billingPeriod = BillingPeriodFactory.build(payment, date);

        BillingCycle cycle = BillingCycle.of(payment).orElseThrow();
        assertThat(cycle.periodStart(date)).isEqualTo(billingPeriod.start());
        assertThat(cycle.nextPeriodStart(date)).isEqualTo(billingPeriod.end().plusDays(1));
    }

    private static Payment payment(Periodicity periodicity, LocalDate startDate) {
        return PaymentGenerator.payment().periodicity(periodicity).startDate(startDate).build();
    }
}
