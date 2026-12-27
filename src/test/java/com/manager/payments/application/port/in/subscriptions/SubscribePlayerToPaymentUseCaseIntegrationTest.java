package com.manager.payments.application.port.in.subscriptions;

import com.manager.payments.adapter.out.persistence.subscriptions.SubscriptionJpaEntity;
import com.manager.payments.application.port.out.PaymentRepository;
import com.manager.payments.application.port.out.PlayerRepository;
import com.manager.payments.application.port.out.ReceiptRepository;
import com.manager.payments.application.port.out.SubscriptionRepository;
import com.manager.payments.generator.PaymentGenerator;
import com.manager.payments.generator.PlayerGenerator;
import com.manager.payments.model.exceptions.SubscriptionAlreadyExistsException;
import com.manager.payments.model.payments.Payment;
import com.manager.payments.model.payments.Periodicity;
import com.manager.payments.model.players.Player;
import com.manager.payments.model.receipts.Receipt;
import com.manager.payments.model.subscriptions.Subscription;
import com.manager.payments.model.subscriptions.SubscriptionStatus;
import com.manager.shared.IntegrationTest;
import jakarta.persistence.EntityManager;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.PageRequest;
import org.springframework.test.context.bean.override.convention.TestBean;
import org.springframework.transaction.annotation.Transactional;

import java.time.Clock;
import java.time.Instant;
import java.time.LocalDate;
import java.time.ZoneId;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

@IntegrationTest
@Transactional
class SubscribePlayerToPaymentUseCaseIntegrationTest {

    private static final LocalDate TODAY = LocalDate.of(2025, 9, 16);

    @TestBean
    private Clock clock;

    @Autowired
    private PlayerRepository playerRepository;

    @Autowired
    private PaymentRepository paymentRepository;

    @Autowired
    private SubscriptionRepository subscriptionRepository;

    @Autowired
    private ReceiptRepository receiptRepository;

    @Autowired
    private SubscribePlayerToPaymentUseCase subscribePlayerToPaymentUseCase;

    @Autowired
    private CancelSubscriptionUseCase cancelSubscriptionUseCase;

    @Autowired
    private EntityManager entityManager;

    private Player player;
    private Payment payment;

    static Clock clock() {
        return Clock.fixed(Instant.parse("2025-09-16T10:00:00Z"), ZoneId.of("Europe/Madrid"));
    }

    @BeforeEach
    void setUp() {
        player = playerRepository.save(PlayerGenerator.player().id(null).build());
        payment = paymentRepository.save(PaymentGenerator.payment().id(null)
                .endDate(LocalDate.of(2026, 6, 30))
                .build());
    }

    @Test
    void shouldPersistSubscriptionAndFirstReceipt() {
        Subscription subscription = subscribe(LocalDate.of(2025, 12, 15));

        SubscriptionJpaEntity saved = entityManager.find(SubscriptionJpaEntity.class, subscription.id());
        assertThat(saved.getStatus()).isEqualTo(SubscriptionStatus.ACTIVE);
        assertThat(saved.getStartDate()).isEqualTo(TODAY);
        assertThat(saved.getEndDate()).isEqualTo(LocalDate.of(2025, 12, 15));
        assertThat(saved.getNextBillingDate()).isEqualTo(LocalDate.of(2025, 10, 1));
        assertThat(receipts()).singleElement().satisfies(receipt -> {
            assertThat(receipt.code()).isEqualTo("12345678-PAY-001-092025");
            assertThat(receipt.amount()).isEqualTo("25.00");
        });
    }

    @Test
    void shouldFailIfSubscriptionAlreadyExists() {
        subscribe(null);

        assertThatThrownBy(() -> subscribe(null)).isInstanceOf(SubscriptionAlreadyExistsException.class);
    }

    @Test
    void shouldNotBillTheSamePeriodTwiceWhenSubscribingAgain() {
        Subscription first = subscribe(null);
        cancelSubscriptionUseCase.cancel(first.id());
        flushAndClear();
        Subscription second = subscribe(null);

        assertThat(entityManager.find(SubscriptionJpaEntity.class, first.id()).getStatus())
                .isEqualTo(SubscriptionStatus.CANCELLED);
        assertThat(subscriptionRepository.findAllActiveByPlayerId(player.id()))
                .extracting(Subscription::id).containsExactly(second.id());
        assertThat(receipts()).hasSize(1);
    }

    @Test
    void shouldBillUniquePaymentEveryTimeThePlayerSubscribes() {
        payment = paymentRepository.save(PaymentGenerator.payment().id(null)
                .code("ONCE")
                .periodicity(Periodicity.ONCE)
                .startDate(null)
                .endDate(null)
                .build());

        Subscription first = subscribe(null);
        subscribe(null);

        assertThat(first.status()).isEqualTo(SubscriptionStatus.ENDED);
        assertThat(receipts()).hasSize(2).extracting(Receipt::code).doesNotHaveDuplicates();
    }

    private Subscription subscribe(LocalDate endDate) {
        Subscription subscription = subscribePlayerToPaymentUseCase.subscribe(player.id(), payment.id(), endDate);
        flushAndClear();
        return subscription;
    }

    private List<Receipt> receipts() {
        return receiptRepository.findAllByPlayerId(player.id(), PageRequest.of(0, 10)).getContent();
    }

    private void flushAndClear() {
        entityManager.flush();
        entityManager.clear();
    }
}
