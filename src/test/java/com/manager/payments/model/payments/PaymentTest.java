package com.manager.payments.model.payments;

import com.manager.payments.generator.PaymentGenerator;
import com.manager.payments.model.exceptions.CannotActivatePaymentException;
import com.manager.payments.model.exceptions.ManuallyExpirePaymentException;
import com.manager.payments.model.exceptions.UpdateStatusExpiredPaymentException;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.EnumSource;

import java.time.LocalDate;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class PaymentTest {

    private static final LocalDate END_DATE = LocalDate.of(2026, 6, 30);

    @Test
    void shouldUpdateNameDescriptionAndStatus() {
        Payment payment = payment(PaymentStatus.ACTIVE);

        Payment updated = payment.update("New name", "New description", PaymentStatus.INACTIVE, END_DATE);

        assertThat(updated).isEqualTo(payment.toBuilder()
                .name("New name")
                .description("New description")
                .status(PaymentStatus.INACTIVE)
                .build());
    }

    @Test
    void shouldActivateInactivePaymentUntilItsEndDate() {
        assertThat(updateStatus(payment(PaymentStatus.INACTIVE), PaymentStatus.ACTIVE, END_DATE).status())
                .isEqualTo(PaymentStatus.ACTIVE);
    }

    @Test
    void shouldFailToActivatePaymentAfterItsEndDate() {
        Payment payment = payment(PaymentStatus.INACTIVE);

        assertThatThrownBy(() -> updateStatus(payment, PaymentStatus.ACTIVE, END_DATE.plusDays(1)))
                .isInstanceOf(CannotActivatePaymentException.class);
    }

    @Test
    void shouldActivateUniquePaymentAtAnyTime() {
        Payment payment = PaymentGenerator.payment().periodicity(Periodicity.ONCE).startDate(null).endDate(null)
                .status(PaymentStatus.INACTIVE).build();

        assertThat(updateStatus(payment, PaymentStatus.ACTIVE, END_DATE).status()).isEqualTo(PaymentStatus.ACTIVE);
    }

    @ParameterizedTest
    @EnumSource(value = PaymentStatus.class, names = {"ACTIVE", "INACTIVE"})
    void shouldFailToChangeStatusOfExpiredPayment(PaymentStatus newStatus) {
        Payment payment = payment(PaymentStatus.EXPIRED);

        assertThatThrownBy(() -> updateStatus(payment, newStatus, END_DATE))
                .isInstanceOf(UpdateStatusExpiredPaymentException.class);
    }

    @ParameterizedTest
    @EnumSource(value = PaymentStatus.class, names = {"ACTIVE", "INACTIVE"})
    void shouldFailToExpirePaymentManually(PaymentStatus currentStatus) {
        Payment payment = payment(currentStatus);

        assertThatThrownBy(() -> updateStatus(payment, PaymentStatus.EXPIRED, END_DATE))
                .isInstanceOf(ManuallyExpirePaymentException.class);
    }

    private static Payment payment(PaymentStatus status) {
        return PaymentGenerator.payment().endDate(END_DATE).status(status).build();
    }

    private static Payment updateStatus(Payment payment, PaymentStatus status, LocalDate currentDate) {
        return payment.update(payment.name(), payment.description(), status, currentDate);
    }
}
