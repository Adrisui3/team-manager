package com.manager.payments.application.port.in.subscriptions;

import com.manager.payments.application.port.out.PaymentRepository;
import com.manager.payments.application.port.out.PlayerRepository;
import com.manager.payments.application.port.out.ReceiptRepository;
import com.manager.payments.application.port.out.SubscriptionRepository;
import com.manager.payments.application.service.subscriptions.SubscribePlayerToPaymentService;
import com.manager.payments.generator.PaymentGenerator;
import com.manager.payments.generator.PlayerGenerator;
import com.manager.payments.generator.SubscriptionGenerator;
import com.manager.payments.model.exceptions.PaymentNotFoundException;
import com.manager.payments.model.exceptions.PlayerNotFoundException;
import com.manager.payments.model.exceptions.SubscriptionAlreadyExistsException;
import com.manager.payments.model.exceptions.SubscriptionNotFoundException;
import com.manager.payments.model.payments.Payment;
import com.manager.payments.model.players.Player;
import com.manager.payments.model.receipts.Receipt;
import com.manager.payments.model.subscriptions.Subscription;
import com.manager.payments.model.subscriptions.SubscriptionStatus;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Captor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.time.Clock;
import java.time.Instant;
import java.time.LocalDate;
import java.time.ZoneId;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.AdditionalAnswers.returnsFirstArg;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class SubscribePlayerToPaymentUseCaseTest {

    private static final LocalDate TODAY = LocalDate.of(2025, 9, 16);
    // Already the 16th in Madrid, but still the 15th in UTC
    private static final Clock CLOCK = Clock.fixed(Instant.parse("2025-09-15T22:30:00Z"), ZoneId.of("Europe/Madrid"));

    private final Player player = PlayerGenerator.player().build();
    private final Payment payment = PaymentGenerator.payment().endDate(LocalDate.of(2026, 6, 30)).build();

    @Mock
    private PlayerRepository playerRepository;

    @Mock
    private PaymentRepository paymentRepository;

    @Mock
    private SubscriptionRepository subscriptionRepository;

    @Mock
    private ReceiptRepository receiptRepository;

    @Captor
    private ArgumentCaptor<Receipt> receiptCaptor;

    private SubscribePlayerToPaymentUseCase subscribePlayerToPaymentUseCase;

    @BeforeEach
    void setUp() {
        subscribePlayerToPaymentUseCase = new SubscribePlayerToPaymentService(subscriptionRepository,
                paymentRepository, playerRepository, receiptRepository, CLOCK);
    }

    @Test
    void shouldSubscribePlayerAndIssueProratedReceipt() {
        givenPlayerAndPayment(payment);
        when(subscriptionRepository.save(any())).then(returnsFirstArg());

        Subscription subscription = subscribePlayerToPaymentUseCase.subscribe(player.id(), payment.id(), null);

        assertThat(subscription.status()).isEqualTo(SubscriptionStatus.ACTIVE);
        assertThat(subscription.startDate()).isEqualTo(TODAY);
        assertThat(subscription.nextBillingDate()).isEqualTo(LocalDate.of(2025, 10, 1));
        verify(receiptRepository).save(receiptCaptor.capture());
        Receipt receipt = receiptCaptor.getValue();
        assertThat(receipt.code()).isEqualTo("12345678-PAY-001-092025");
        assertThat(receipt.amount()).isEqualByComparingTo(new BigDecimal("25.00"));
        assertThat(receipt.issuedDate()).isEqualTo(TODAY);
    }

    @Test
    void shouldNotIssueReceiptWhenPaymentStartsInTheFuture() {
        Payment futurePayment = payment.toBuilder().startDate(LocalDate.of(2025, 11, 1)).build();
        givenPlayerAndPayment(futurePayment);
        when(subscriptionRepository.save(any())).then(returnsFirstArg());

        Subscription subscription = subscribePlayerToPaymentUseCase.subscribe(player.id(), payment.id(), null);

        assertThat(subscription.startDate()).isEqualTo(LocalDate.of(2025, 11, 1));
        verifyNoInteractions(receiptRepository);
    }

    @Test
    void shouldNotIssueReceiptWhenPeriodWasAlreadyBilled() {
        givenPlayerAndPayment(payment);
        when(receiptRepository.existsByCode("12345678-PAY-001-092025")).thenReturn(true);

        subscribePlayerToPaymentUseCase.subscribe(player.id(), payment.id(), null);

        verify(receiptRepository, never()).save(any());
        verify(subscriptionRepository).save(any());
    }

    @Test
    void shouldFailIfSubscriptionAlreadyExists() {
        givenPlayerAndPayment(payment);
        when(subscriptionRepository.existsActiveByPlayerIdAndPaymentId(player.id(), payment.id())).thenReturn(true);

        assertThatThrownBy(() -> subscribePlayerToPaymentUseCase.subscribe(player.id(), payment.id(), null))
                .isInstanceOf(SubscriptionAlreadyExistsException.class);
        verify(subscriptionRepository, never()).save(any());
        verifyNoInteractions(receiptRepository);
    }

    @Test
    void shouldCancelSubscriptionWhenUnsubscribing() {
        Subscription subscription = SubscriptionGenerator.subscription().player(player).payment(payment).build();
        when(playerRepository.existsById(player.id())).thenReturn(true);
        when(paymentRepository.existsById(payment.id())).thenReturn(true);
        when(subscriptionRepository.findActiveByPlayerIdAndPaymentId(player.id(), payment.id()))
                .thenReturn(Optional.of(subscription));

        subscribePlayerToPaymentUseCase.unsubscribe(player.id(), payment.id());

        verify(subscriptionRepository).save(subscription.toBuilder()
                .status(SubscriptionStatus.CANCELLED)
                .endDate(TODAY)
                .build());
    }

    @Test
    void shouldFailToUnsubscribeWhenPlayerDoesNotExist() {
        assertThatThrownBy(() -> subscribePlayerToPaymentUseCase.unsubscribe(player.id(), payment.id()))
                .isInstanceOf(PlayerNotFoundException.class);
    }

    @Test
    void shouldFailToUnsubscribeWhenPaymentDoesNotExist() {
        when(playerRepository.existsById(player.id())).thenReturn(true);

        assertThatThrownBy(() -> subscribePlayerToPaymentUseCase.unsubscribe(player.id(), payment.id()))
                .isInstanceOf(PaymentNotFoundException.class);
    }

    @Test
    void shouldFailToUnsubscribeWhenThereIsNoActiveSubscription() {
        when(playerRepository.existsById(player.id())).thenReturn(true);
        when(paymentRepository.existsById(payment.id())).thenReturn(true);

        assertThatThrownBy(() -> subscribePlayerToPaymentUseCase.unsubscribe(player.id(), payment.id()))
                .isInstanceOf(SubscriptionNotFoundException.class);
        verify(subscriptionRepository, never()).save(any());
    }

    private void givenPlayerAndPayment(Payment payment) {
        when(playerRepository.findById(player.id())).thenReturn(Optional.of(player));
        when(paymentRepository.findById(payment.id())).thenReturn(Optional.of(payment));
    }
}
