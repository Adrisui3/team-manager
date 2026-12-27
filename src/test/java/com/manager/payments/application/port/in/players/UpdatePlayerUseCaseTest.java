package com.manager.payments.application.port.in.players;

import com.manager.payments.adapter.in.rest.dto.request.UpdatePlayerRequestDTO;
import com.manager.payments.application.port.out.PlayerRepository;
import com.manager.payments.application.port.out.SubscriptionRepository;
import com.manager.payments.application.service.players.UpdatePlayerService;
import com.manager.payments.generator.PlayerGenerator;
import com.manager.payments.generator.SubscriptionGenerator;
import com.manager.payments.model.players.Player;
import com.manager.payments.model.players.PlayerStatus;
import com.manager.payments.model.subscriptions.Subscription;
import com.manager.payments.model.subscriptions.SubscriptionStatus;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.Clock;
import java.time.Instant;
import java.time.LocalDate;
import java.time.ZoneId;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.AdditionalAnswers.returnsFirstArg;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class UpdatePlayerUseCaseTest {

    private static final LocalDate TODAY = LocalDate.of(2025, 12, 5);
    private static final Clock CLOCK = Clock.fixed(Instant.parse("2025-12-05T10:00:00Z"), ZoneId.of("Europe/Madrid"));

    @Mock
    private PlayerRepository playerRepository;

    @Mock
    private SubscriptionRepository subscriptionRepository;

    private UpdatePlayerUseCase updatePlayerUseCase;

    @BeforeEach
    void setUp() {
        updatePlayerUseCase = new UpdatePlayerService(playerRepository, subscriptionRepository, CLOCK);
        when(playerRepository.save(any())).then(returnsFirstArg());
    }

    @Test
    void shouldCancelActiveSubscriptionsWhenDisablingPlayer() {
        Player player = PlayerGenerator.player().build();
        Subscription first = SubscriptionGenerator.subscription().player(player).build();
        Subscription second = SubscriptionGenerator.subscription().player(player).build();
        when(playerRepository.findById(player.id())).thenReturn(Optional.of(player));
        when(subscriptionRepository.findAllActiveByPlayerId(player.id())).thenReturn(List.of(first, second));

        Player updated = updatePlayerUseCase.updatePlayer(player.id(), request(player, PlayerStatus.DISABLED));

        assertThat(updated.status()).isEqualTo(PlayerStatus.DISABLED);
        verify(subscriptionRepository).save(cancelled(first));
        verify(subscriptionRepository).save(cancelled(second));
    }

    @ParameterizedTest
    @CsvSource({"ENABLED, ENABLED", "DISABLED, ENABLED", "DISABLED, DISABLED"})
    void shouldNotCancelSubscriptionsOtherwise(PlayerStatus currentStatus, PlayerStatus newStatus) {
        Player player = PlayerGenerator.player().status(currentStatus).build();
        when(playerRepository.findById(player.id())).thenReturn(Optional.of(player));

        Player updated = updatePlayerUseCase.updatePlayer(player.id(), request(player, newStatus));

        assertThat(updated.status()).isEqualTo(newStatus);
        verifyNoInteractions(subscriptionRepository);
    }

    private static Subscription cancelled(Subscription subscription) {
        return subscription.toBuilder().status(SubscriptionStatus.CANCELLED).endDate(TODAY).build();
    }

    private static UpdatePlayerRequestDTO request(Player player, PlayerStatus status) {
        return new UpdatePlayerRequestDTO(player.name(), player.surname(), player.email(), player.secondaryEmail(),
                player.birthDate(), player.phoneNumber(), player.secondaryPhoneNumber(), player.category(), status,
                player.gender());
    }
}
