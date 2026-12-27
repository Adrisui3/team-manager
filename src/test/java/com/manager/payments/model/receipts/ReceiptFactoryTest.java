package com.manager.payments.model.receipts;

import com.manager.payments.generator.PaymentGenerator;
import com.manager.payments.generator.PlayerGenerator;
import com.manager.payments.generator.SubscriptionGenerator;
import com.manager.payments.model.payments.Payment;
import com.manager.payments.model.payments.Periodicity;
import com.manager.payments.model.players.Player;
import com.manager.payments.model.subscriptions.Subscription;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

import java.math.BigDecimal;
import java.time.LocalDate;

import static org.assertj.core.api.Assertions.assertThat;

class ReceiptFactoryTest {

    private final Player player = PlayerGenerator.player().personalId("123456789A").build();

    @Test
    void shouldBuildCompleteReceiptFromPeriodStart() {
        Subscription subscription = subscription(Periodicity.MONTHLY, "50.00", LocalDate.of(2026, 6, 30),
                LocalDate.of(2025, 10, 1));
        LocalDate issuedDate = LocalDate.of(2025, 9, 3);

        Receipt receipt = ReceiptFactory.buildFromPeriodStart(subscription, LocalDate.of(2025, 9, 1), issuedDate);

        assertThat(receipt).isEqualTo(Receipt.builder()
                .code("123456789A-PAY-001-092025")
                .amount(new BigDecimal("50.00"))
                .issuedDate(issuedDate)
                .expiryDate(LocalDate.of(2025, 9, 18))
                .periodStartDate(LocalDate.of(2025, 9, 1))
                .periodEndDate(LocalDate.of(2025, 9, 30))
                .status(ReceiptStatus.PENDING)
                .player(player)
                .payment(subscription.payment())
                .build());
    }

    @Test
    void shouldBillFromPeriodStartEvenWhenBillingDateIsLater() {
        Subscription subscription = subscription(Periodicity.MONTHLY, "50.00", LocalDate.of(2026, 6, 30),
                LocalDate.of(2025, 10, 1));
        LocalDate billingDate = LocalDate.of(2025, 9, 16);

        assertThat(ReceiptFactory.buildFromPeriodStart(subscription, billingDate, billingDate).amount())
                .isEqualTo("50.00");
    }

    @ParameterizedTest
    @CsvSource({
            // periodicity, amount, first billed day, subscription end, next billing, period start, period end, expected
            "MONTHLY,   50.00, 2025-09-01, 2026-06-30, 2025-10-01, 2025-09-01, 2025-09-30, 50.00",
            "MONTHLY,   50.00, 2025-09-16, 2026-06-30, 2025-10-01, 2025-09-01, 2025-09-30, 25.00",
            "MONTHLY,   50.00, 2025-09-30, 2026-06-30, 2025-10-01, 2025-09-01, 2025-09-30, 1.67",
            // the subscription ends before the period does
            "MONTHLY,   50.00, 2025-09-01, 2025-09-15, 2025-10-01, 2025-09-01, 2025-09-30, 25.00",
            "MONTHLY,   50.00, 2025-09-16, 2025-09-18, 2025-10-01, 2025-09-01, 2025-09-30, 5.00",
            // 61 of 91 days
            "QUARTERLY, 90.00, 2025-10-01, 2026-06-30, 2025-12-01, 2025-09-01, 2025-11-30, 60.33",
            // 30 of 92 days
            "QUARTERLY, 90.00, 2026-06-01, 2026-06-30, 2026-09-01, 2026-06-01, 2026-08-31, 29.35"
    })
    void shouldProrateBilledDays(Periodicity periodicity, String amount, LocalDate firstBilledDay, LocalDate endDate,
                                 LocalDate nextBillingDate, LocalDate periodStart, LocalDate periodEnd,
                                 String expectedAmount) {
        Subscription subscription = subscription(periodicity, amount, endDate, nextBillingDate);

        Receipt receipt = ReceiptFactory.buildFromCurrentDate(subscription, firstBilledDay, firstBilledDay);

        assertThat(receipt.amount()).isEqualTo(expectedAmount);
        assertThat(receipt.periodStartDate()).isEqualTo(periodStart);
        assertThat(receipt.periodEndDate()).isEqualTo(periodEnd);
    }

    @Test
    void shouldBuildReceiptForUniquePayment() {
        LocalDate today = LocalDate.of(2025, 10, 16);
        Payment payment = PaymentGenerator.payment()
                .periodicity(Periodicity.ONCE)
                .amount(new BigDecimal("50.00"))
                .startDate(null)
                .endDate(null)
                .build();
        Subscription subscription = SubscriptionGenerator.subscription()
                .player(player)
                .payment(payment)
                .endDate(null)
                .nextBillingDate(null)
                .build();

        Receipt receipt = ReceiptFactory.buildFromCurrentDate(subscription, today, today);

        assertThat(receipt.amount()).isEqualTo("50.00");
        assertThat(receipt.code()).matches("123456789A-PAY-001-[A-HJ-NP-Z2-9]{6}");
        assertThat(receipt.issuedDate()).isEqualTo(today);
        assertThat(receipt.expiryDate()).isEqualTo(today.plusDays(15));
        assertThat(receipt.periodStartDate()).isNull();
        assertThat(receipt.periodEndDate()).isNull();
    }

    private Subscription subscription(Periodicity periodicity, String amount, LocalDate endDate,
                                      LocalDate nextBillingDate) {
        return SubscriptionGenerator.subscription()
                .player(player)
                .payment(PaymentGenerator.payment()
                        .periodicity(periodicity)
                        .amount(new BigDecimal(amount))
                        .endDate(LocalDate.of(2026, 6, 30))
                        .build())
                .endDate(endDate)
                .nextBillingDate(nextBillingDate)
                .build();
    }
}
