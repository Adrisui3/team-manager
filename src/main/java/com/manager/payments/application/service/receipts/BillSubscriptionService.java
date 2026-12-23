package com.manager.payments.application.service.receipts;

import com.manager.payments.application.port.out.ReceiptRepository;
import com.manager.payments.application.port.out.SubscriptionRepository;
import com.manager.payments.model.receipts.Receipt;
import com.manager.payments.model.receipts.ReceiptFactory;
import com.manager.payments.model.subscriptions.Subscription;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;

@Service
@Transactional
@RequiredArgsConstructor
public class BillSubscriptionService {

    private final SubscriptionRepository subscriptionRepository;
    private final ReceiptRepository receiptRepository;

    public Receipt bill(Subscription subscription, LocalDate currentDate) {
        LocalDate billingDate = subscription.nextBillingDate();
        Subscription updatedSubscription = subscription.progressNextBillingDate(billingDate);
        subscriptionRepository.save(updatedSubscription);

        Receipt receipt = billingDate.equals(subscription.startDate())
                ? ReceiptFactory.buildFromCurrentDate(updatedSubscription, billingDate, currentDate)
                : ReceiptFactory.buildFromPeriodStart(updatedSubscription, billingDate, currentDate);
        return receiptRepository.save(receipt);
    }
}
