package com.manager.payments.application.port.in.receipts;

import com.manager.payments.application.port.out.PaymentRepository;
import com.manager.payments.application.port.out.PlayerRepository;
import com.manager.payments.application.port.out.ReceiptRepository;
import com.manager.payments.application.port.out.SubscriptionRepository;
import com.manager.payments.generator.PaymentGenerator;
import com.manager.payments.generator.PlayerGenerator;
import com.manager.payments.generator.ReceiptGenerator;
import com.manager.payments.generator.SubscriptionGenerator;
import com.manager.payments.model.payments.Payment;
import com.manager.payments.model.players.Player;
import com.manager.payments.model.subscriptions.Subscription;
import com.manager.shared.IntegrationTest;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.test.jdbc.JdbcTestUtils;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.Map;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.entry;

/**
 * Not transactional on purpose: every subscription is billed in its own transaction, and a transaction opened by the
 * test would merge them all into one.
 */
@IntegrationTest
class IssueNewReceiptsUseCaseIntegrationTest {

    private static final LocalDate BILLING_DATE = LocalDate.of(2025, 10, 1);

    @Autowired
    private PlayerRepository playerRepository;

    @Autowired
    private PaymentRepository paymentRepository;

    @Autowired
    private SubscriptionRepository subscriptionRepository;

    @Autowired
    private ReceiptRepository receiptRepository;

    @Autowired
    private JdbcTemplate jdbcTemplate;

    @Autowired
    private IssueNewReceiptsUseCase issueNewReceiptsUseCase;

    private Payment payment;

    @BeforeEach
    void setUp() {
        clean();
        payment = paymentRepository.save(PaymentGenerator.payment().id(null)
                .endDate(LocalDate.of(2026, 6, 30))
                .build());
    }

    @AfterEach
    void clean() {
        JdbcTestUtils.deleteFromTables(jdbcTemplate, "receipt", "subscription", "payment", "player");
    }

    @Test
    void shouldIssueReceiptAndProgressSubscription() {
        Subscription subscription = subscribe(player("FIRST"));

        issueNewReceiptsUseCase.issueNewReceipts(BILLING_DATE);

        assertThat(receiptAmounts()).containsExactly(entry("FIRST-PAY-001-102025", new BigDecimal("50.00")));
        assertThat(nextBillingDate(subscription)).isEqualTo(LocalDate.of(2025, 11, 1));
    }

    @Test
    void shouldNotIssueRepeatedReceiptsWhenRunTwice() {
        subscribe(player("FIRST"));

        issueNewReceiptsUseCase.issueNewReceipts(BILLING_DATE);
        issueNewReceiptsUseCase.issueNewReceipts(BILLING_DATE);

        assertThat(receiptAmounts()).hasSize(1);
    }

    @Test
    void shouldRollBackOnlyTheSubscriptionThatFails() {
        Player failingPlayer = player("FAILING");
        Subscription failing = subscribe(failingPlayer);
        Subscription working = subscribe(player("WORKING"));
        receiptRepository.save(ReceiptGenerator.receipt()
                .code("FAILING-PAY-001-102025")
                .amount(new BigDecimal("1.00"))
                .player(failingPlayer)
                .payment(payment)
                .build());

        issueNewReceiptsUseCase.issueNewReceipts(BILLING_DATE);

        assertThat(receiptAmounts()).containsOnly(
                entry("FAILING-PAY-001-102025", new BigDecimal("1.00")),
                entry("WORKING-PAY-001-102025", new BigDecimal("50.00")));
        assertThat(nextBillingDate(failing)).isEqualTo(BILLING_DATE);
        assertThat(nextBillingDate(working)).isEqualTo(LocalDate.of(2025, 11, 1));
    }

    private Player player(String personalId) {
        return playerRepository.save(PlayerGenerator.player().id(null).personalId(personalId).build());
    }

    private Subscription subscribe(Player player) {
        return subscriptionRepository.save(SubscriptionGenerator.subscription()
                .id(null)
                .player(player)
                .payment(payment)
                .nextBillingDate(BILLING_DATE)
                .build());
    }

    private Map<String, BigDecimal> receiptAmounts() {
        List<Map.Entry<String, BigDecimal>> receipts = jdbcTemplate.query("SELECT code, amount FROM receipt",
                (rs, _) -> Map.entry(rs.getString("code"), rs.getBigDecimal("amount")));
        return Map.ofEntries(receipts.toArray(Map.Entry[]::new));
    }

    private LocalDate nextBillingDate(Subscription subscription) {
        return jdbcTemplate.queryForObject("SELECT next_billing_date FROM subscription WHERE id = ?",
                LocalDate.class, subscription.id());
    }
}
