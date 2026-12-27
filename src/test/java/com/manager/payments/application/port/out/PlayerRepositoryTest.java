package com.manager.payments.application.port.out;

import com.manager.payments.generator.PaymentGenerator;
import com.manager.payments.generator.PlayerGenerator;
import com.manager.payments.generator.SubscriptionGenerator;
import com.manager.payments.model.payments.Payment;
import com.manager.payments.model.players.Player;
import com.manager.payments.model.subscriptions.SubscriptionStatus;
import com.manager.shared.IntegrationTest;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.PageRequest;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;

import static org.assertj.core.api.Assertions.assertThat;

@IntegrationTest
@Transactional
class PlayerRepositoryTest {

    @Autowired
    private PlayerRepository playerRepository;

    @Autowired
    private PaymentRepository paymentRepository;

    @Autowired
    private SubscriptionRepository subscriptionRepository;

    @Test
    void shouldFindPlayersWithoutPaymentAssignedIgnoringCancelledSubscriptions() {
        Payment payment = paymentRepository.save(PaymentGenerator.payment().id(null)
                .endDate(LocalDate.of(2026, 6, 30)).build());
        savePlayer("NONE");
        subscribe(savePlayer("CANCELLED"), payment, SubscriptionStatus.CANCELLED);
        subscribe(savePlayer("ACTIVE"), payment, SubscriptionStatus.ACTIVE);
        subscribe(savePlayer("ENDED"), payment, SubscriptionStatus.ENDED);
        Player resubscribed = savePlayer("RESUBSCRIBED");
        subscribe(resubscribed, payment, SubscriptionStatus.CANCELLED);
        subscribe(resubscribed, payment, SubscriptionStatus.ACTIVE);

        assertThat(playerRepository.findAll("", null, null, null, null, true, null, PageRequest.of(0, 10)))
                .extracting(Player::personalId)
                .containsExactlyInAnyOrder("NONE", "CANCELLED");
    }

    private Player savePlayer(String personalId) {
        return playerRepository.save(PlayerGenerator.player().id(null).personalId(personalId).build());
    }

    private void subscribe(Player player, Payment payment, SubscriptionStatus status) {
        subscriptionRepository.save(SubscriptionGenerator.subscription().id(null).player(player).payment(payment)
                .status(status).build());
    }
}
