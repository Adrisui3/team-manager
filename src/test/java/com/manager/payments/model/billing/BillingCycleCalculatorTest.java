package com.manager.payments.model.billing;

import com.manager.payments.generator.PaymentGenerator;
import com.manager.payments.model.payments.Payment;
import com.manager.payments.model.payments.Periodicity;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

import java.time.LocalDate;

import static org.assertj.core.api.Assertions.assertThat;

class BillingCycleCalculatorTest {

    @ParameterizedTest
    @CsvSource({
            "2026-05-15, 2026-05-01, 2026-06-01",
            "2026-05-01, 2026-05-01, 2026-06-01",
            "2026-05-31, 2026-05-01, 2026-06-01",
            "2026-12-15, 2026-12-01, 2027-01-01"
    })
    void shouldAlignMonthlyPeriodsToCalendarMonths(LocalDate date, LocalDate periodStart, LocalDate nextBillingDate) {
        Payment payment = payment(Periodicity.MONTHLY, LocalDate.of(2025, 9, 1));

        assertThat(BillingCycleCalculator.periodStart(payment, date)).isEqualTo(periodStart);
        assertThat(BillingCycleCalculator.nextBillingDate(payment, date)).isEqualTo(nextBillingDate);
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
                                                        LocalDate nextBillingDate) {
        Payment payment = payment(Periodicity.QUARTERLY, paymentStart);

        assertThat(BillingCycleCalculator.periodStart(payment, date)).isEqualTo(periodStart);
        assertThat(BillingCycleCalculator.nextBillingDate(payment, date)).isEqualTo(nextBillingDate);
    }

    @Test
    void shouldNotHaveCycleForUniquePayment() {
        Payment payment = payment(Periodicity.ONCE, null);
        LocalDate date = LocalDate.of(2026, 5, 15);

        assertThat(BillingCycleCalculator.periodStart(payment, date)).isNull();
        assertThat(BillingCycleCalculator.nextBillingDate(payment, date)).isNull();
    }

    private static Payment payment(Periodicity periodicity, LocalDate startDate) {
        return PaymentGenerator.payment().periodicity(periodicity).startDate(startDate).build();
    }
}
