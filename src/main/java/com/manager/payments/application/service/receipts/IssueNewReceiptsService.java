package com.manager.payments.application.service.receipts;

import com.manager.payments.application.port.in.receipts.IssueNewReceiptsUseCase;
import com.manager.payments.application.port.out.SubscriptionRepository;
import com.manager.payments.model.receipts.Receipt;
import com.manager.payments.model.subscriptions.Subscription;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.util.List;

@Slf4j
@Service
@RequiredArgsConstructor
public class IssueNewReceiptsService implements IssueNewReceiptsUseCase {

    private final SubscriptionRepository subscriptionRepository;
    private final BillSubscriptionService billSubscriptionService;

    @Override
    public void issueNewReceipts(LocalDate currentDate) {
        List<Subscription> subscriptions = subscriptionRepository.findAllForBilling(currentDate);
        int issued = 0;
        int failed = 0;
        for (Subscription subscription : subscriptions) {
            try {
                Receipt receipt = billSubscriptionService.bill(subscription, currentDate);
                log.info("Generated receipt {} for player {} under subscription {}", receipt.id(),
                        subscription.player().id(), subscription.id());
                issued++;
            } catch (RuntimeException e) {
                log.error("Failed to bill subscription {}", subscription.id(), e);
                failed++;
            }
        }

        log.info("Billing run for {}: {} receipts issued, {} failed", currentDate, issued, failed);
    }
}
