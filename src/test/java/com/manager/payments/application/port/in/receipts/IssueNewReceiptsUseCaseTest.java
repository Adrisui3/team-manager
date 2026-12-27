package com.manager.payments.application.port.in.receipts;

import com.manager.payments.application.port.out.ReceiptRepository;
import com.manager.payments.application.port.out.SubscriptionRepository;
import com.manager.payments.application.service.receipts.BillSubscriptionService;
import com.manager.payments.application.service.receipts.IssueNewReceiptsService;
import com.manager.payments.generator.PlayerGenerator;
import com.manager.payments.generator.SubscriptionGenerator;
import com.manager.payments.model.receipts.Receipt;
import com.manager.payments.model.receipts.ReceiptStatus;
import com.manager.payments.model.subscriptions.Subscription;
import com.manager.payments.model.subscriptions.SubscriptionStatus;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Captor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.AdditionalAnswers.returnsFirstArg;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.argThat;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class IssueNewReceiptsUseCaseTest {

    private static final LocalDate BILLING_DATE = LocalDate.of(2025, 10, 1);

    @Mock
    private SubscriptionRepository subscriptionRepository;

    @Mock
    private ReceiptRepository receiptRepository;

    @Captor
    private ArgumentCaptor<Receipt> captor;

    private IssueNewReceiptsUseCase issueNewReceiptsUseCase;

    @BeforeEach
    void setUp() {
        issueNewReceiptsUseCase = new IssueNewReceiptsService(subscriptionRepository,
                new BillSubscriptionService(subscriptionRepository, receiptRepository));
    }

    @Test
    void shouldIssueCompleteReceiptAndProgressSubscription() {
        Subscription subscription = SubscriptionGenerator.subscription().nextBillingDate(BILLING_DATE).build();
        givenSubscriptionsToBill(BILLING_DATE, subscription);
        when(receiptRepository.save(any())).then(returnsFirstArg());

        issueNewReceiptsUseCase.issueNewReceipts(BILLING_DATE);

        verify(receiptRepository).save(captor.capture());
        assertThat(captor.getValue()).isEqualTo(Receipt.builder()
                .code("12345678-PAY-001-102025")
                .amount(new BigDecimal("50.00"))
                .issuedDate(BILLING_DATE)
                .expiryDate(LocalDate.of(2025, 10, 16))
                .periodStartDate(BILLING_DATE)
                .periodEndDate(LocalDate.of(2025, 10, 31))
                .status(ReceiptStatus.PENDING)
                .player(subscription.player())
                .payment(subscription.payment())
                .build());
        verify(subscriptionRepository).save(subscription.toBuilder()
                .nextBillingDate(LocalDate.of(2025, 11, 1))
                .build());
    }

    @Test
    void shouldBillTheDuePeriodWhenTheJobRunsLate() {
        LocalDate today = LocalDate.of(2025, 11, 3);
        givenSubscriptionsToBill(today,
                SubscriptionGenerator.subscription().nextBillingDate(BILLING_DATE).build());
        when(receiptRepository.save(any())).then(returnsFirstArg());

        issueNewReceiptsUseCase.issueNewReceipts(today);

        verify(receiptRepository).save(captor.capture());
        Receipt receipt = captor.getValue();
        assertThat(receipt.periodStartDate()).isEqualTo(BILLING_DATE);
        assertThat(receipt.amount()).isEqualTo("50.00");
        assertThat(receipt.issuedDate()).isEqualTo(today);
    }

    @Test
    void shouldProrateFirstReceiptWhenSubscriptionStartsMidMonth() {
        LocalDate startDate = LocalDate.of(2025, 9, 16);
        givenSubscriptionsToBill(startDate,
                SubscriptionGenerator.subscription().startDate(startDate).nextBillingDate(startDate).build());
        when(receiptRepository.save(any())).then(returnsFirstArg());

        issueNewReceiptsUseCase.issueNewReceipts(startDate);

        verify(receiptRepository).save(captor.capture());
        Receipt receipt = captor.getValue();
        assertThat(receipt.amount()).isEqualTo("25.00");
        assertThat(receipt.periodStartDate()).isEqualTo(LocalDate.of(2025, 9, 1));
        assertThat(receipt.periodEndDate()).isEqualTo(LocalDate.of(2025, 9, 30));
    }

    @Test
    void shouldEndSubscriptionAfterItsLastReceipt() {
        Subscription subscription = SubscriptionGenerator.subscription()
                .nextBillingDate(BILLING_DATE)
                .endDate(LocalDate.of(2025, 10, 31))
                .build();
        givenSubscriptionsToBill(BILLING_DATE, subscription);
        when(receiptRepository.save(any())).then(returnsFirstArg());

        issueNewReceiptsUseCase.issueNewReceipts(BILLING_DATE);

        verify(subscriptionRepository).save(argThat(saved -> saved.status() == SubscriptionStatus.ENDED));
        verify(receiptRepository).save(any());
    }

    @Test
    void shouldKeepBillingWhenOneSubscriptionFails() {
        Subscription failing = SubscriptionGenerator.subscription()
                .player(PlayerGenerator.player().personalId("FAILING").build()).build();
        Subscription working = SubscriptionGenerator.subscription()
                .player(PlayerGenerator.player().personalId("WORKING").build()).build();
        givenSubscriptionsToBill(BILLING_DATE, failing, working);
        when(receiptRepository.save(any())).thenAnswer(invocation -> {
            Receipt receipt = invocation.getArgument(0);
            if (receipt.player().equals(failing.player())) {
                throw new IllegalStateException("Cannot save receipt");
            }
            return receipt;
        });

        issueNewReceiptsUseCase.issueNewReceipts(BILLING_DATE);

        verify(receiptRepository).save(argThat(receipt -> receipt.player().equals(working.player())));
    }

    @Test
    void shouldNotIssueReceiptsWhenNothingIsDue() {
        givenSubscriptionsToBill(BILLING_DATE);

        issueNewReceiptsUseCase.issueNewReceipts(BILLING_DATE);

        verify(receiptRepository, never()).save(any());
    }

    private void givenSubscriptionsToBill(LocalDate date, Subscription... subscriptions) {
        when(subscriptionRepository.findAllForBilling(date)).thenReturn(List.of(subscriptions));
    }
}
