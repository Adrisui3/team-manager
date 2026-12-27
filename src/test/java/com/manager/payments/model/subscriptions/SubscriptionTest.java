package com.manager.payments.model.subscriptions;

import com.manager.payments.generator.SubscriptionGenerator;
import com.manager.payments.model.exceptions.SubscriptionNotActiveException;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.EnumSource;

import java.time.LocalDate;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class SubscriptionTest {

    private static final LocalDate START_DATE = LocalDate.of(2025, 9, 10);

    @ParameterizedTest
    @CsvSource({
            // end date, expected status
            "2026-06-30, ACTIVE",
            // ends on the next billing date: that day is still billed
            "2025-11-01, ACTIVE",
            "2025-10-31, ENDED"
    })
    void shouldProgressNextBillingDate(LocalDate endDate, SubscriptionStatus expectedStatus) {
        Subscription subscription = SubscriptionGenerator.subscription()
                .endDate(endDate)
                .nextBillingDate(LocalDate.of(2025, 10, 1))
                .build();

        Subscription progressed = subscription.progressNextBillingDate(subscription.nextBillingDate());

        assertThat(progressed).isEqualTo(subscription.toBuilder()
                .nextBillingDate(LocalDate.of(2025, 11, 1))
                .status(expectedStatus)
                .build());
    }

    @ParameterizedTest
    @CsvSource({
            // subscription end, today, expected end
            "2026-06-30, 2025-12-05, 2025-12-05",
            // cancelled before it starts
            "2026-06-30, 2025-09-01, 2025-09-10",
            // cancelled after it ended
            "2025-11-30, 2025-12-05, 2025-11-30"
    })
    void shouldSetEndDateWhenCancelled(LocalDate endDate, LocalDate today, LocalDate expectedEndDate) {
        Subscription subscription = SubscriptionGenerator.subscription()
                .startDate(START_DATE)
                .endDate(endDate)
                .build();

        assertThat(subscription.cancel(today)).isEqualTo(subscription.toBuilder()
                .status(SubscriptionStatus.CANCELLED)
                .endDate(expectedEndDate)
                .build());
    }

    @ParameterizedTest
    @EnumSource(value = SubscriptionStatus.class, names = "ACTIVE", mode = EnumSource.Mode.EXCLUDE)
    void shouldNotCancelSubscriptionsThatAreNotActive(SubscriptionStatus status) {
        Subscription subscription = SubscriptionGenerator.subscription().status(status).build();

        assertThatThrownBy(() -> subscription.cancel(LocalDate.of(2025, 12, 5)))
                .isInstanceOf(SubscriptionNotActiveException.class)
                .hasMessageContaining(status.name());
    }

    @Test
    void shouldCancelSubscriptionWithoutEndDate() {
        Subscription subscription = SubscriptionGenerator.subscription().endDate(null).build();
        LocalDate today = LocalDate.of(2025, 12, 5);

        Subscription cancelled = subscription.cancel(today);

        assertThat(cancelled.status()).isEqualTo(SubscriptionStatus.CANCELLED);
        assertThat(cancelled.endDate()).isEqualTo(today);
    }
}
