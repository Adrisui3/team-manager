package com.manager.payments.application.service.players;

import com.manager.payments.application.port.in.players.SubscribePlayerToPaymentUseCase;
import com.manager.payments.application.port.out.PaymentRepository;
import com.manager.payments.application.port.out.SubscriptionRepository;
import com.manager.payments.application.port.out.PlayerRepository;
import com.manager.payments.model.subscriptions.Subscription;
import com.manager.payments.model.subscriptions.SubscriptionFactory;
import com.manager.payments.model.exceptions.SubscriptionAlreadyExistsException;
import com.manager.payments.model.exceptions.SubscriptionNotFoundException;
import com.manager.payments.model.exceptions.PaymentNotFoundException;
import com.manager.payments.model.exceptions.PlayerNotFoundException;
import com.manager.payments.model.payments.Payment;
import com.manager.payments.model.players.Player;
import jakarta.annotation.Nullable;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.UUID;

@Service
@Transactional
@RequiredArgsConstructor
public class SubscribePlayerToPaymentService implements SubscribePlayerToPaymentUseCase {

    private final SubscriptionRepository subscriptionRepository;
    private final PaymentRepository paymentRepository;
    private final PlayerRepository playerRepository;

    @Override
    public Subscription subscribe(UUID playerId, UUID paymentId, @Nullable LocalDate endDate) {
        Player player = playerRepository.findById(playerId).orElseThrow(() -> PlayerNotFoundException.byId(playerId));
        Payment payment =
                paymentRepository.findById(paymentId).orElseThrow(() -> new PaymentNotFoundException(paymentId));
        if (subscriptionRepository.existsByPlayerIdAndPaymentId(playerId, paymentId)) {
            throw new SubscriptionAlreadyExistsException(playerId, paymentId);
        }

        Subscription subscription = SubscriptionFactory.build(player, payment, endDate);
        return subscriptionRepository.save(subscription);
    }

    @Override
    public void unsubscribe(UUID playerId, UUID paymentId) {
        if (!playerRepository.existsById(playerId)) {
            throw PlayerNotFoundException.byId(playerId);
        }

        if (!paymentRepository.existsById(paymentId)) {
            throw new PaymentNotFoundException(paymentId);
        }

        if (!subscriptionRepository.existsByPlayerIdAndPaymentId(playerId, paymentId)) {
            throw new SubscriptionNotFoundException(playerId, paymentId);
        }

        subscriptionRepository.deleteByPlayerIdAndPaymentId(playerId, paymentId);
    }
}
