package com.manager.payments.application.service.subscriptions;

import com.manager.payments.application.port.in.subscriptions.SubscribePlayerToPaymentUseCase;
import com.manager.payments.application.port.out.PaymentRepository;
import com.manager.payments.application.port.out.ReceiptRepository;
import com.manager.payments.application.port.out.SubscriptionRepository;
import com.manager.payments.application.port.out.PlayerRepository;
import com.manager.payments.model.receipts.Receipt;
import com.manager.payments.model.receipts.ReceiptFactory;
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

import java.time.Clock;
import java.time.LocalDate;
import java.util.UUID;

@Service
@Transactional
@RequiredArgsConstructor
public class SubscribePlayerToPaymentService implements SubscribePlayerToPaymentUseCase {

    private final SubscriptionRepository subscriptionRepository;
    private final PaymentRepository paymentRepository;
    private final PlayerRepository playerRepository;
    private final ReceiptRepository receiptRepository;
    private final Clock clock;

    @Override
    public Subscription subscribe(UUID playerId, UUID paymentId, @Nullable LocalDate endDate) {
        Player player = playerRepository.findById(playerId).orElseThrow(() -> PlayerNotFoundException.byId(playerId));
        Payment payment =
                paymentRepository.findById(paymentId).orElseThrow(() -> new PaymentNotFoundException(paymentId));
        if (subscriptionRepository.existsActiveByPlayerIdAndPaymentId(playerId, paymentId)) {
            throw new SubscriptionAlreadyExistsException(playerId, paymentId);
        }

        LocalDate today = LocalDate.now(clock);
        Subscription subscription = SubscriptionFactory.build(player, payment, today, endDate);

        if (!subscription.startDate().isAfter(today)) {
            Receipt receipt = ReceiptFactory.buildFromCurrentDate(subscription, today, today);
            if (!receiptRepository.existsByCode(receipt.code())){
                receiptRepository.save(receipt);
            }
        }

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

        Subscription subscription = subscriptionRepository.findActiveByPlayerIdAndPaymentId(playerId, paymentId)
                .orElseThrow(() -> SubscriptionNotFoundException.byPlayerAndPayment(playerId, paymentId));
        subscriptionRepository.save(subscription.cancel(LocalDate.now(clock)));
    }
}
