package com.manager.payments.application.port.in.payments;

import com.manager.payments.adapter.in.rest.dto.request.UpdatePaymentRequestDTO;
import com.manager.payments.application.port.out.PaymentRepository;
import com.manager.payments.application.port.out.SubscriptionRepository;
import com.manager.payments.application.service.payments.UpdatePaymentService;
import com.manager.payments.generator.PaymentGenerator;
import com.manager.payments.generator.SubscriptionGenerator;
import com.manager.payments.model.payments.Payment;
import com.manager.payments.model.payments.PaymentStatus;
import com.manager.payments.model.subscriptions.Subscription;
import com.manager.payments.model.subscriptions.SubscriptionStatus;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.AdditionalAnswers.returnsFirstArg;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class UpdatePaymentUseCaseTest {

    private static final LocalDate TODAY = LocalDate.of(2025, 12, 5);

    @Mock
    private PaymentRepository paymentRepository;

    @Mock
    private SubscriptionRepository subscriptionRepository;

    private UpdatePaymentUseCase updatePaymentUseCase;

    @BeforeEach
    void setUp() {
        updatePaymentUseCase = new UpdatePaymentService(paymentRepository, subscriptionRepository);
        when(paymentRepository.save(any())).then(returnsFirstArg());
    }

    @Test
    void shouldCancelActiveSubscriptionsWhenDeactivatingPayment() {
        Payment payment = payment(PaymentStatus.ACTIVE);
        Subscription first = SubscriptionGenerator.subscription().payment(payment).build();
        Subscription second = SubscriptionGenerator.subscription().payment(payment).build();
        when(paymentRepository.findById(payment.id())).thenReturn(Optional.of(payment));
        when(subscriptionRepository.findAllActiveByPaymentId(payment.id())).thenReturn(List.of(first, second));

        Payment updated = update(payment, PaymentStatus.INACTIVE);

        assertThat(updated.status()).isEqualTo(PaymentStatus.INACTIVE);
        verify(subscriptionRepository).save(cancelled(first));
        verify(subscriptionRepository).save(cancelled(second));
    }

    @ParameterizedTest
    @CsvSource({"ACTIVE, ACTIVE", "INACTIVE, ACTIVE", "INACTIVE, INACTIVE", "EXPIRED, EXPIRED"})
    void shouldNotCancelSubscriptionsOtherwise(PaymentStatus currentStatus, PaymentStatus newStatus) {
        Payment payment = payment(currentStatus);
        when(paymentRepository.findById(payment.id())).thenReturn(Optional.of(payment));

        Payment updated = update(payment, newStatus);

        assertThat(updated.status()).isEqualTo(newStatus);
        verifyNoInteractions(subscriptionRepository);
    }

    private Payment update(Payment payment, PaymentStatus status) {
        return updatePaymentUseCase.updatePayment(payment.id(),
                new UpdatePaymentRequestDTO(payment.name(), payment.description(), status), TODAY);
    }

    private static Payment payment(PaymentStatus status) {
        return PaymentGenerator.payment().endDate(LocalDate.of(2026, 6, 30)).status(status).build();
    }

    private static Subscription cancelled(Subscription subscription) {
        return subscription.toBuilder().status(SubscriptionStatus.CANCELLED).endDate(TODAY).build();
    }
}
