package com.manager.payments.application.service.receipts;

import com.manager.payments.application.port.in.receipts.IssueNewReceiptsUseCase;
import com.manager.payments.application.port.out.SubscriptionRepository;
import com.manager.payments.application.port.out.ReceiptRepository;
import com.manager.payments.model.subscriptions.Subscription;
import com.manager.payments.model.billing.BillingProcessor;
import com.manager.payments.model.receipts.Receipt;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import java.util.function.Predicate;

@Service
@Transactional
@RequiredArgsConstructor
@Slf4j
public class IssueNewReceiptsService implements IssueNewReceiptsUseCase {

    private final SubscriptionRepository subscriptionRepository;
    private final ReceiptRepository receiptRepository;

    @Override
    public void issueNewReceipts(LocalDate date) {
        List<Subscription> subscriptions =
                subscriptionRepository.findAllForBilling(date);
        for (Subscription subscription : subscriptions) {
            Predicate<Receipt> playerExists = switch (subscription.payment().periodicity()) {
                case MONTHLY, QUARTERLY -> receiptRepository::existsByPlayerPaymentAndPeriod;
                case ONCE -> receiptRepository::existsByPlayerAndPayment;
            };
            Optional<Receipt> optionalReceipt = BillingProcessor.process(subscription, date, playerExists);
            optionalReceipt.ifPresent(receipt -> {
                receiptRepository.save(receipt);
                log.info("Generated receipt for player {}", subscription.player().id());
            });
        }
    }
}
