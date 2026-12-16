package com.manager.payments.model.subscriptions;

import com.manager.payments.generator.PaymentGenerator;
import com.manager.payments.generator.PlayerGenerator;
import com.manager.payments.model.exceptions.InvalidSubscriptionEndDateException;
import com.manager.payments.model.payments.Payment;
import com.manager.payments.model.payments.Periodicity;
import com.manager.payments.model.players.Player;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

import java.time.LocalDate;
import java.time.YearMonth;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class SubscriptionFactoryTest {

    private static final LocalDate TODAY = LocalDate.now();
    private static final LocalDate PAYMENT_END_DATE = TODAY.plusMonths(6);

    private final Player player = PlayerGenerator.player().build();
    private final Payment payment = PaymentGenerator.payment()
            .startDate(TODAY.minusMonths(1))
            .endDate(PAYMENT_END_DATE)
            .build();
    private final Payment uniquePayment = PaymentGenerator.payment()
            .periodicity(Periodicity.ONCE)
            .startDate(null)
            .endDate(null)
            .build();

    @Test
    void shouldBuildOpenEndedSubscriptionWithoutEndDate() {
        Subscription subscription = SubscriptionFactory.build(player, payment, null);

        assertThat(subscription.endDate()).isNull();
        assertThat(subscription.status()).isEqualTo(SubscriptionStatus.ACTIVE);
    }

    @Test
    void shouldSetEndDate() {
        LocalDate endDate = TODAY.plusMonths(2);

        assertThat(SubscriptionFactory.build(player, payment, endDate).endDate()).isEqualTo(endDate);
    }

    @Test
    void shouldAcceptTodayAsEndDate() {
        assertThat(SubscriptionFactory.build(player, payment, TODAY).endDate()).isEqualTo(TODAY);
    }

    @Test
    void shouldAcceptPaymentEndDateAsEndDate() {
        assertThat(SubscriptionFactory.build(player, payment, PAYMENT_END_DATE).endDate())
                .isEqualTo(PAYMENT_END_DATE);
    }

    @Test
    void shouldAcceptAnyFutureEndDateForUniquePayment() {
        LocalDate endDate = TODAY.plusYears(5);

        assertThat(SubscriptionFactory.build(player, uniquePayment, endDate).endDate()).isEqualTo(endDate);
    }

    @Test
    void shouldFailWhenEndDateIsInThePast() {
        LocalDate endDate = TODAY.minusDays(1);

        assertThatThrownBy(() -> SubscriptionFactory.build(player, payment, endDate))
                .isInstanceOf(InvalidSubscriptionEndDateException.class)
                .hasMessageContaining("start date");
    }

    @Test
    void shouldFailWhenEndDateIsAfterPaymentEndDate() {
        LocalDate endDate = PAYMENT_END_DATE.plusDays(1);

        assertThatThrownBy(() -> SubscriptionFactory.build(player, payment, endDate))
                .isInstanceOf(InvalidSubscriptionEndDateException.class)
                .hasMessageContaining("payment end date");
    }

    @Test
    void shouldSetNextBillingDate() {
        Subscription subscription = SubscriptionFactory.build(player, payment, null);

        assertThat(subscription.nextBillingDate())
                .isEqualTo(YearMonth.from(subscription.startDate()).plusMonths(1).atDay(1));
    }

    @ParameterizedTest
    @CsvSource({
            // periodicity, payment start, payment end, enrolment, subscription end, expected
            "QUARTERLY, 2026-01-01, 2027-12-31, 2026-05-15,           , 2026-07-01",
            "QUARTERLY, 2026-01-01, 2027-12-31, 2026-07-01,           , 2026-10-01",
            "QUARTERLY, 2026-09-01, 2027-06-30, 2026-09-15,           , 2026-12-01",
            "QUARTERLY, 2026-09-01, 2027-06-30, 2027-01-10,           , 2027-03-01",
            "QUARTERLY, 2026-09-01, 2027-06-30, 2026-12-01,           , 2027-03-01",
            "MONTHLY,   2026-01-01, 2027-12-31, 2026-12-15,           , 2027-01-01",
            // payment not started yet
            "MONTHLY,   2026-09-01, 2027-06-30, 2026-07-15,           , 2026-09-01",
            "MONTHLY,   2026-09-15, 2027-06-30, 2026-07-15,           , 2026-09-15",
            // ends on the next billing date: that day is still billed
            "MONTHLY,   2026-01-01, 2027-12-31, 2026-12-15, 2027-01-01, 2027-01-01",
            // ends before the next billing date
            "MONTHLY,   2026-01-01, 2027-12-31, 2026-12-15, 2026-12-31, ",
            "MONTHLY,   2026-01-01, 2026-12-31, 2026-12-15,           , ",
            "MONTHLY,   2026-09-01, 2027-06-30, 2026-07-15, 2026-08-31, "
    })
    void shouldComputeNextBillingDate(Periodicity periodicity, LocalDate paymentStart, LocalDate paymentEnd,
                                      LocalDate startDate, LocalDate endDate, LocalDate expected) {
        Payment recurringPayment = PaymentGenerator.payment()
                .periodicity(periodicity)
                .startDate(paymentStart)
                .endDate(paymentEnd)
                .build();

        assertThat(SubscriptionFactory.nextBillingDate(recurringPayment, startDate, endDate)).isEqualTo(expected);
    }

    @Test
    void shouldNotHaveNextBillingDateForUniquePayment() {
        assertThat(SubscriptionFactory.nextBillingDate(uniquePayment, TODAY, null)).isNull();
    }
}
