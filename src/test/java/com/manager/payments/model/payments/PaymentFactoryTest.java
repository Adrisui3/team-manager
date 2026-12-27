package com.manager.payments.model.payments;

import com.manager.payments.model.exceptions.PaymentAlreadyExpired;
import com.manager.payments.model.exceptions.PaymentInvalidDateInterval;
import com.manager.payments.model.exceptions.PeriodicPaymentWithoutIntervalException;
import com.manager.payments.model.exceptions.UniquePaymentWithIntervalException;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.EnumSource;

import java.math.BigDecimal;
import java.time.LocalDate;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class PaymentFactoryTest {

    private static final LocalDate TODAY = LocalDate.of(2026, 5, 15);

    @ParameterizedTest
    @EnumSource(value = Periodicity.class, names = {"MONTHLY", "QUARTERLY"})
    void shouldBuildActiveRecurringPayment(Periodicity periodicity) {
        Payment payment = build(TODAY, TODAY.plusDays(30), periodicity);

        assertThat(payment.status()).isEqualTo(PaymentStatus.ACTIVE);
        assertThat(payment.startDate()).isEqualTo(TODAY);
        assertThat(payment.endDate()).isEqualTo(TODAY.plusDays(30));
        assertThat(payment.amount()).isEqualTo(new BigDecimal("50.00"));
    }

    @Test
    void shouldBuildActivePaymentWhenItStartsInTheFuture() {
        Payment payment = build(TODAY.plusDays(1), TODAY.plusDays(30), Periodicity.MONTHLY);

        assertThat(payment.status()).isEqualTo(PaymentStatus.ACTIVE);
    }

    @Test
    void shouldBuildActiveUniquePayment() {
        Payment payment = build(null, null, Periodicity.ONCE);

        assertThat(payment.status()).isEqualTo(PaymentStatus.ACTIVE);
        assertThat(payment.startDate()).isNull();
        assertThat(payment.endDate()).isNull();
    }

    @Test
    void shouldAcceptPaymentEndingToday() {
        assertThat(build(TODAY.minusDays(30), TODAY, Periodicity.MONTHLY).endDate()).isEqualTo(TODAY);
    }

    @Test
    void shouldFailWhenPeriodicPaymentHasNoInterval() {
        assertThatThrownBy(() -> build(null, null, Periodicity.MONTHLY))
                .isInstanceOf(PeriodicPaymentWithoutIntervalException.class);
    }

    @Test
    void shouldFailWhenUniquePaymentHasInterval() {
        assertThatThrownBy(() -> build(TODAY.plusDays(1), TODAY.plusDays(30), Periodicity.ONCE))
                .isInstanceOf(UniquePaymentWithIntervalException.class);
    }

    @Test
    void shouldFailWhenStartDateIsAfterEndDate() {
        assertThatThrownBy(() -> build(TODAY.plusDays(2), TODAY.plusDays(1), Periodicity.MONTHLY))
                .isInstanceOf(PaymentInvalidDateInterval.class);
    }

    @Test
    void shouldFailWhenEndDateIsInThePast() {
        assertThatThrownBy(() -> build(TODAY.minusDays(30), TODAY.minusDays(1), Periodicity.MONTHLY))
                .isInstanceOf(PaymentAlreadyExpired.class);
    }

    private static Payment build(LocalDate startDate, LocalDate endDate, Periodicity periodicity) {
        return PaymentFactory.build("CODE", BigDecimal.valueOf(50), "name", "desc", startDate, endDate, periodicity,
                TODAY);
    }
}
