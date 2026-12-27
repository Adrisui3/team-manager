package com.manager.payments.model.subscriptions;

import com.manager.payments.generator.PaymentGenerator;
import com.manager.payments.generator.PlayerGenerator;
import com.manager.payments.model.exceptions.DisabledPlayerException;
import com.manager.payments.model.exceptions.InvalidSubscriptionEndDateException;
import com.manager.payments.model.exceptions.PaymentExpiredException;
import com.manager.payments.model.exceptions.PaymentInactiveException;
import com.manager.payments.model.payments.Payment;
import com.manager.payments.model.payments.PaymentStatus;
import com.manager.payments.model.payments.Periodicity;
import com.manager.payments.model.players.Player;
import com.manager.payments.model.players.PlayerStatus;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

import java.time.LocalDate;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class SubscriptionFactoryTest {

    private static final LocalDate TODAY = LocalDate.of(2026, 5, 15);
    private static final LocalDate PAYMENT_START_DATE = LocalDate.of(2026, 1, 1);
    private static final LocalDate PAYMENT_END_DATE = LocalDate.of(2026, 12, 31);

    private final Player player = PlayerGenerator.player().build();
    private final Payment payment = recurringPayment().build();
    private final Payment uniquePayment = PaymentGenerator.payment()
            .periodicity(Periodicity.ONCE)
            .startDate(null)
            .endDate(null)
            .build();

    @Test
    void shouldBuildSubscriptionUntilPaymentEndDateByDefault() {
        Subscription subscription = SubscriptionFactory.build(player, payment, TODAY, null);

        assertThat(subscription).isEqualTo(Subscription.builder()
                .player(player)
                .payment(payment)
                .status(SubscriptionStatus.ACTIVE)
                .startDate(TODAY)
                .endDate(PAYMENT_END_DATE)
                .nextBillingDate(LocalDate.of(2026, 6, 1))
                .build());
    }

    @ParameterizedTest
    @CsvSource({
            // requested, effective
            "2026-05-15, 2026-05-15",
            "2026-07-20, 2026-07-20",
            "2026-12-31, 2026-12-31",
            // after the payment end date: capped
            "2027-01-01, 2026-12-31"
    })
    void shouldLimitEndDateToPaymentEndDate(LocalDate requested, LocalDate effective) {
        assertThat(SubscriptionFactory.build(player, payment, TODAY, requested).endDate()).isEqualTo(effective);
    }

    @ParameterizedTest
    @CsvSource({
            // periodicity, payment start, payment end, today, subscription end, start, next billing, status
            "QUARTERLY, 2026-01-01, 2027-12-31, 2026-05-15,           , 2026-05-15, 2026-07-01, ACTIVE",
            "QUARTERLY, 2026-01-01, 2027-12-31, 2026-07-01,           , 2026-07-01, 2026-10-01, ACTIVE",
            "QUARTERLY, 2026-09-01, 2027-06-30, 2026-09-15,           , 2026-09-15, 2026-12-01, ACTIVE",
            "QUARTERLY, 2026-09-01, 2027-06-30, 2027-01-10,           , 2027-01-10, 2027-03-01, ACTIVE",
            "MONTHLY,   2026-01-01, 2027-12-31, 2026-12-15,           , 2026-12-15, 2027-01-01, ACTIVE",
            // payment not started yet: billed for the first time when it starts
            "MONTHLY,   2026-09-01, 2027-06-30, 2026-07-15,           , 2026-09-01, 2026-09-01, ACTIVE",
            "MONTHLY,   2026-09-15, 2027-06-30, 2026-07-15,           , 2026-09-15, 2026-09-15, ACTIVE",
            "QUARTERLY, 2026-09-15, 2027-06-30, 2026-07-15,           , 2026-09-15, 2026-09-15, ACTIVE",
            // ends on the next billing date: that day is still billed
            "MONTHLY,   2026-01-01, 2027-12-31, 2026-12-15, 2027-01-01, 2026-12-15, 2027-01-01, ACTIVE",
            // ends before the next billing date: nothing left to bill
            "MONTHLY,   2026-01-01, 2027-12-31, 2026-12-15, 2026-12-31, 2026-12-15, 2027-01-01, ENDED",
            "MONTHLY,   2026-01-01, 2026-12-31, 2026-12-15,           , 2026-12-15, 2027-01-01, ENDED",
            // last day of the payment
            "MONTHLY,   2026-01-01, 2026-12-31, 2026-12-31,           , 2026-12-31, 2027-01-01, ENDED"
    })
    void shouldComputeBillingDatesAndStatus(Periodicity periodicity, LocalDate paymentStart, LocalDate paymentEnd,
                                            LocalDate today, LocalDate endDate, LocalDate expectedStart,
                                            LocalDate expectedNextBilling, SubscriptionStatus expectedStatus) {
        Payment recurringPayment = PaymentGenerator.payment()
                .periodicity(periodicity)
                .startDate(paymentStart)
                .endDate(paymentEnd)
                .build();

        Subscription subscription = SubscriptionFactory.build(player, recurringPayment, today, endDate);

        assertThat(subscription.startDate()).isEqualTo(expectedStart);
        assertThat(subscription.nextBillingDate()).isEqualTo(expectedNextBilling);
        assertThat(subscription.status()).isEqualTo(expectedStatus);
    }

    @Test
    void shouldBuildEndedSubscriptionForUniquePayment() {
        Subscription subscription = SubscriptionFactory.build(player, uniquePayment, TODAY, TODAY.plusYears(5));

        assertThat(subscription).isEqualTo(Subscription.builder()
                .player(player)
                .payment(uniquePayment)
                .status(SubscriptionStatus.ENDED)
                .startDate(TODAY)
                .build());
    }

    @Test
    void shouldFailWhenEndDateIsInThePast() {
        assertThatThrownBy(() -> SubscriptionFactory.build(player, payment, TODAY, TODAY.minusDays(1)))
                .isInstanceOf(InvalidSubscriptionEndDateException.class)
                .hasMessageContaining("start date");
    }

    @Test
    void shouldFailWhenEndDateIsBeforeThePaymentStarts() {
        Payment futurePayment = recurringPayment().startDate(LocalDate.of(2026, 9, 1)).build();

        assertThatThrownBy(() -> SubscriptionFactory.build(player, futurePayment, TODAY, LocalDate.of(2026, 8, 31)))
                .isInstanceOf(InvalidSubscriptionEndDateException.class)
                .hasMessageContaining("2026-09-01");
    }

    @Test
    void shouldFailWhenPlayerIsDisabled() {
        Player disabledPlayer = PlayerGenerator.player().status(PlayerStatus.DISABLED).build();

        assertThatThrownBy(() -> SubscriptionFactory.build(disabledPlayer, payment, TODAY, null))
                .isInstanceOf(DisabledPlayerException.class);
    }

    @Test
    void shouldFailWhenPaymentIsExpired() {
        Payment expiredPayment = recurringPayment().status(PaymentStatus.EXPIRED).build();

        assertThatThrownBy(() -> SubscriptionFactory.build(player, expiredPayment, TODAY, null))
                .isInstanceOf(PaymentExpiredException.class);
    }

    @Test
    void shouldFailWhenPaymentHasEndedButIsNotMarkedAsExpiredYet() {
        Payment endedPayment = recurringPayment().endDate(TODAY.minusDays(1)).build();

        assertThatThrownBy(() -> SubscriptionFactory.build(player, endedPayment, TODAY, null))
                .isInstanceOf(PaymentExpiredException.class);
    }

    @Test
    void shouldFailWhenPaymentIsInactive() {
        Payment inactivePayment = recurringPayment().status(PaymentStatus.INACTIVE).build();

        assertThatThrownBy(() -> SubscriptionFactory.build(player, inactivePayment, TODAY, null))
                .isInstanceOf(PaymentInactiveException.class);
    }

    private static PaymentGenerator recurringPayment() {
        return PaymentGenerator.payment().startDate(PAYMENT_START_DATE).endDate(PAYMENT_END_DATE);
    }
}
