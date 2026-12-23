package com.manager.payments.application.port.in.players;

import com.manager.payments.adapter.out.persistence.subscriptions.SubscriptionJpaEntity;
import com.manager.payments.application.port.out.PaymentRepository;
import com.manager.payments.application.port.out.SubscriptionRepository;
import com.manager.payments.application.port.out.PlayerRepository;
import com.manager.payments.generator.PaymentGenerator;
import com.manager.payments.generator.PlayerGenerator;
import com.manager.payments.model.subscriptions.Subscription;
import com.manager.payments.model.exceptions.SubscriptionAlreadyExistsException;
import com.manager.payments.model.payments.Payment;
import com.manager.payments.model.players.Player;
import jakarta.persistence.EntityManager;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

@SpringBootTest
@ActiveProfiles("test")
@Transactional
class SubscribePlayerToPaymentUseCaseIntegrationTest {

    @Autowired
    private PlayerRepository playerRepository;

    @Autowired
    private PaymentRepository paymentRepository;

    @Autowired
    private SubscriptionRepository subscriptionRepository;

    @Autowired
    private SubscribePlayerToPaymentUseCase subscribePlayerToPaymentUseCase;

    @Autowired
    private EntityManager entityManager;

    @Test
    void shouldSubscribePlayerToPayment() {
        Player player = playerRepository.save(PlayerGenerator.player().id(null).build());
        Payment payment = paymentRepository.save(PaymentGenerator.payment().id(null).build());

        subscribePlayerToPaymentUseCase.subscribe(player.id(), payment.id(), null);

        assertThat(subscriptionRepository.existsActiveByPlayerIdAndPaymentId(player.id(), payment.id())).isTrue();
    }

    @Test
    void shouldPersistEndDate() {
        LocalDate endDate = LocalDate.now().plusMonths(2);
        Player player = playerRepository.save(PlayerGenerator.player().id(null).build());
        Payment payment = paymentRepository.save(PaymentGenerator.payment().id(null)
                .startDate(LocalDate.now().minusMonths(1))
                .endDate(LocalDate.now().plusMonths(6))
                .build());

        Subscription subscription = subscribePlayerToPaymentUseCase.subscribe(player.id(), payment.id(), endDate);
        entityManager.flush();
        entityManager.clear();

        SubscriptionJpaEntity saved = entityManager.find(SubscriptionJpaEntity.class, subscription.id());
        assertThat(saved.getEndDate()).isEqualTo(endDate);
    }

    @Test
    void shouldFailIfSubscriptionAlreadyExists() {
        Player player = playerRepository.save(PlayerGenerator.player().id(null).build());
        Payment payment = paymentRepository.save(PaymentGenerator.payment().id(null).build());
        subscriptionRepository.save(Subscription.builder()
                .player(player)
                .payment(payment)
                .build());

        assertThatThrownBy(() -> subscribePlayerToPaymentUseCase.subscribe(player.id(), payment.id(), null))
                .isInstanceOf(SubscriptionAlreadyExistsException.class);
    }
}
