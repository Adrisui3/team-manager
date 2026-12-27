package com.manager.payments.application.port.out;

import com.manager.payments.adapter.out.persistence.subscriptions.SubscriptionJpaRepository;
import com.manager.payments.generator.PaymentGenerator;
import com.manager.payments.generator.PlayerGenerator;
import com.manager.payments.generator.SubscriptionGenerator;
import com.manager.payments.model.payments.Payment;
import com.manager.payments.model.payments.PaymentStatus;
import com.manager.payments.model.players.Player;
import com.manager.payments.model.players.PlayerStatus;
import com.manager.payments.model.subscriptions.Subscription;
import com.manager.payments.model.subscriptions.SubscriptionStatus;
import com.manager.shared.IntegrationTest;
import jakarta.persistence.EntityManager;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.EnumSource;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

@IntegrationTest
@Transactional
class SubscriptionRepositoryTest {

    private static final LocalDate BILLING_DATE = LocalDate.of(2025, 10, 1);

    @Autowired
    private PlayerRepository playerRepository;

    @Autowired
    private PaymentRepository paymentRepository;

    @Autowired
    private SubscriptionRepository subscriptionRepository;

    @Autowired
    private SubscriptionJpaRepository subscriptionJpaRepository;

    @Autowired
    private EntityManager entityManager;

    private Player player;
    private Payment payment;

    @BeforeEach
    void setUp() {
        player = playerRepository.save(PlayerGenerator.player().id(null).build());
        payment = savePayment("FIRST", PaymentStatus.ACTIVE);
    }

    @ParameterizedTest
    @EnumSource(SubscriptionStatus.class)
    void shouldFindSubscriptionByIdWhateverItsStatus(SubscriptionStatus status) {
        Subscription subscription = save(player, payment, status);
        flushAndClear();

        assertThat(subscriptionRepository.findById(subscription.id())).hasValueSatisfying(found -> {
            assertThat(found.id()).isEqualTo(subscription.id());
            assertThat(found.status()).isEqualTo(status);
            assertThat(found.player().id()).isEqualTo(player.id());
            assertThat(found.payment().id()).isEqualTo(payment.id());
        });
    }

    @Test
    void shouldNotFindSubscriptionWithUnknownId() {
        assertThat(subscriptionRepository.findById(UUID.randomUUID())).isEmpty();
    }

    @ParameterizedTest
    @CsvSource({
            "2025-09-30, false",
            "2025-10-01, true",
            "2025-10-02, true"
    })
    void shouldFindSubscriptionsForBillingOnceTheyAreDue(LocalDate date, boolean found) {
        Subscription subscription = save(player, payment, SubscriptionStatus.ACTIVE);
        flushAndClear();

        assertThat(subscriptionRepository.findAllForBilling(date)).extracting(Subscription::id)
                .isEqualTo(found ? List.of(subscription.id()) : List.of());
    }

    @ParameterizedTest
    @EnumSource(value = SubscriptionStatus.class, names = "ACTIVE", mode = EnumSource.Mode.EXCLUDE)
    void shouldNotBillSubscriptionsThatAreNotActive(SubscriptionStatus status) {
        save(player, payment, status);
        flushAndClear();

        assertThat(subscriptionRepository.findAllForBilling(BILLING_DATE)).isEmpty();
    }

    @Test
    void shouldNotBillDisabledPlayers() {
        Player disabledPlayer = playerRepository.save(PlayerGenerator.player().id(null).personalId("DISABLED")
                .status(PlayerStatus.DISABLED).build());
        save(disabledPlayer, payment, SubscriptionStatus.ACTIVE);
        flushAndClear();

        assertThat(subscriptionRepository.findAllForBilling(BILLING_DATE)).isEmpty();
    }

    @ParameterizedTest
    @EnumSource(value = PaymentStatus.class, names = "ACTIVE", mode = EnumSource.Mode.EXCLUDE)
    void shouldNotBillPaymentsThatAreNotActive(PaymentStatus status) {
        save(player, savePayment("OTHER", status), SubscriptionStatus.ACTIVE);
        flushAndClear();

        assertThat(subscriptionRepository.findAllForBilling(BILLING_DATE)).isEmpty();
    }

    @Test
    void shouldRejectTwoActiveSubscriptionsToTheSamePayment() {
        save(player, payment, SubscriptionStatus.ACTIVE);
        save(player, payment, SubscriptionStatus.ACTIVE);

        assertThatThrownBy(subscriptionJpaRepository::flush)
                .isInstanceOf(DataIntegrityViolationException.class)
                .hasMessageContaining("uq_subscription_active_player_payment");
    }

    @Test
    void shouldAllowActiveSubscriptionNextToFinishedOnes() {
        save(player, payment, SubscriptionStatus.CANCELLED);
        save(player, payment, SubscriptionStatus.CANCELLED);
        save(player, payment, SubscriptionStatus.ENDED);
        Subscription active = save(player, payment, SubscriptionStatus.ACTIVE);
        flushAndClear();

        assertThat(subscriptionRepository.findActiveByPlayerIdAndPaymentId(player.id(), payment.id()))
                .hasValueSatisfying(found -> assertThat(found.id()).isEqualTo(active.id()));
    }

    @Test
    void shouldFindEachPaymentOfAPlayerOnceIgnoringCancelledSubscriptions() {
        Payment endedPayment = savePayment("SECOND", PaymentStatus.ACTIVE);
        Payment cancelledPayment = savePayment("THIRD", PaymentStatus.ACTIVE);
        save(player, payment, SubscriptionStatus.CANCELLED);
        save(player, payment, SubscriptionStatus.ENDED);
        save(player, payment, SubscriptionStatus.ACTIVE);
        save(player, endedPayment, SubscriptionStatus.ENDED);
        save(player, cancelledPayment, SubscriptionStatus.CANCELLED);
        flushAndClear();

        Page<Payment> payments = subscriptionRepository.findAllPaymentsByPlayerId(player.id(),
                PageRequest.of(0, 1, Sort.by("code")));

        assertThat(payments.getTotalElements()).isEqualTo(2);
        assertThat(payments.getContent()).extracting(Payment::code).containsExactly("FIRST");
    }

    private Payment savePayment(String code, PaymentStatus status) {
        return paymentRepository.save(PaymentGenerator.payment().id(null).code(code).status(status)
                .endDate(LocalDate.of(2026, 6, 30)).build());
    }

    private Subscription save(Player player, Payment payment, SubscriptionStatus status) {
        return subscriptionRepository.save(SubscriptionGenerator.subscription().id(null).player(player)
                .payment(payment).status(status).nextBillingDate(BILLING_DATE).build());
    }

    private void flushAndClear() {
        entityManager.flush();
        entityManager.clear();
    }
}
