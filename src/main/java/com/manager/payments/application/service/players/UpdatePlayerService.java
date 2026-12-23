package com.manager.payments.application.service.players;

import com.manager.payments.adapter.in.rest.dto.request.UpdatePlayerRequestDTO;
import com.manager.payments.application.port.in.players.UpdatePlayerUseCase;
import com.manager.payments.application.port.out.PlayerRepository;
import com.manager.payments.application.port.out.SubscriptionRepository;
import com.manager.payments.model.exceptions.PlayerNotFoundException;
import com.manager.payments.model.players.Player;
import com.manager.payments.model.players.PlayerStatus;
import com.manager.payments.model.subscriptions.Subscription;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Clock;
import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

@Service
@Transactional
@RequiredArgsConstructor
public class UpdatePlayerService implements UpdatePlayerUseCase {

    private final PlayerRepository playerRepository;
    private final SubscriptionRepository subscriptionRepository;
    private final Clock clock;

    @Override
    public Player updatePlayer(UUID playerId, UpdatePlayerRequestDTO request) {
        Player player =
                playerRepository.findById(playerId).orElseThrow(() -> PlayerNotFoundException.byId(playerId));

        Player updatedPlayer = player.toBuilder()
                .name(request.name())
                .surname(request.surname())
                .email(request.email())
                .secondaryEmail(request.secondaryEmail())
                .birthDate(request.birthDate())
                .phoneNumber(request.phoneNumber())
                .secondaryPhoneNumber(request.secondaryPhoneNumber())
                .category(request.category())
                .status(request.status())
                .gender(request.gender())
                .build();

        if (request.status() == PlayerStatus.DISABLED && player.status() == PlayerStatus.ENABLED){
            subscriptionRepository.findAllActiveByPlayerId(playerId).forEach(subscription -> {
                subscriptionRepository.save(subscription.cancel(LocalDate.now(clock)));
            });
        }

        return playerRepository.save(updatedPlayer);
    }
}
