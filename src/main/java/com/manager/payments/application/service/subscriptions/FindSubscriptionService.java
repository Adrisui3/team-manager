package com.manager.payments.application.service.subscriptions;

import com.manager.payments.application.port.in.subscriptions.FindSubscriptionUseCase;
import com.manager.payments.application.port.out.PlayerRepository;
import com.manager.payments.application.port.out.SubscriptionRepository;
import com.manager.payments.model.exceptions.PlayerNotFoundException;
import com.manager.payments.model.exceptions.SubscriptionNotFoundException;
import com.manager.payments.model.subscriptions.Subscription;
import com.manager.payments.model.subscriptions.SubscriptionStatus;
import jakarta.annotation.Nullable;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;

@Service
@Transactional
@RequiredArgsConstructor
public class FindSubscriptionService implements FindSubscriptionUseCase {

    private final SubscriptionRepository subscriptionRepository;
    private final PlayerRepository playerRepository;

    @Override
    public Subscription findById(UUID subscriptionId) {
        return subscriptionRepository.findById(subscriptionId).orElseThrow(() -> SubscriptionNotFoundException.byId(subscriptionId));
    }

    @Override
    public Page<Subscription> findByPlayerIdAndStatus(UUID playerId, @Nullable SubscriptionStatus status, Pageable pageable) {
        if (!playerRepository.existsById(playerId)){
            throw PlayerNotFoundException.byId(playerId);
        }

        return subscriptionRepository.findAllByPlayerId(playerId, status, pageable);
    }
}
