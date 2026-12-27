package com.manager.payments.application.port.in.subscriptions;

import com.manager.payments.application.port.out.SubscriptionRepository;
import com.manager.payments.application.service.subscriptions.CancelSubscriptionService;
import com.manager.payments.generator.SubscriptionGenerator;
import com.manager.payments.model.exceptions.SubscriptionNotActiveException;
import com.manager.payments.model.exceptions.SubscriptionNotFoundException;
import com.manager.payments.model.subscriptions.Subscription;
import com.manager.payments.model.subscriptions.SubscriptionStatus;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.EnumSource;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.Clock;
import java.time.Instant;
import java.time.LocalDate;
import java.time.ZoneId;
import java.util.Optional;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.AdditionalAnswers.returnsFirstArg;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class CancelSubscriptionUseCaseTest {

    private static final LocalDate TODAY = LocalDate.of(2025, 9, 16);
    // Already the 16th in Madrid, but still the 15th in UTC
    private static final Clock CLOCK = Clock.fixed(Instant.parse("2025-09-15T22:30:00Z"), ZoneId.of("Europe/Madrid"));

    @Mock
    private SubscriptionRepository subscriptionRepository;

    private CancelSubscriptionUseCase cancelSubscriptionUseCase;

    @BeforeEach
    void setUp() {
        cancelSubscriptionUseCase = new CancelSubscriptionService(subscriptionRepository, CLOCK);
    }

    @Test
    void shouldCancelActiveSubscription() {
        Subscription subscription = SubscriptionGenerator.subscription().build();
        Subscription expected = subscription.toBuilder()
                .status(SubscriptionStatus.CANCELLED)
                .endDate(TODAY)
                .build();
        when(subscriptionRepository.findById(subscription.id())).thenReturn(Optional.of(subscription));
        when(subscriptionRepository.save(any())).thenAnswer(returnsFirstArg());

        Subscription cancelled = cancelSubscriptionUseCase.cancel(subscription.id());

        assertThat(cancelled).isEqualTo(expected);
        verify(subscriptionRepository).save(expected);
    }

    @Test
    void shouldFailWhenSubscriptionDoesNotExist() {
        UUID subscriptionId = UUID.randomUUID();
        when(subscriptionRepository.findById(subscriptionId)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> cancelSubscriptionUseCase.cancel(subscriptionId))
                .isInstanceOf(SubscriptionNotFoundException.class)
                .hasMessageContaining(subscriptionId.toString());
        verify(subscriptionRepository, never()).save(any());
    }

    @ParameterizedTest
    @EnumSource(value = SubscriptionStatus.class, names = "ACTIVE", mode = EnumSource.Mode.EXCLUDE)
    void shouldFailWhenSubscriptionIsNotActive(SubscriptionStatus status) {
        Subscription subscription = SubscriptionGenerator.subscription().status(status).build();
        when(subscriptionRepository.findById(subscription.id())).thenReturn(Optional.of(subscription));

        assertThatThrownBy(() -> cancelSubscriptionUseCase.cancel(subscription.id()))
                .isInstanceOf(SubscriptionNotActiveException.class);
        verify(subscriptionRepository, never()).save(any());
    }
}
