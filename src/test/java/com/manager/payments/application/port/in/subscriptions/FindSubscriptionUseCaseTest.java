package com.manager.payments.application.port.in.subscriptions;

import com.manager.payments.application.port.out.SubscriptionRepository;
import com.manager.payments.application.service.subscriptions.FindSubscriptionService;
import com.manager.payments.generator.SubscriptionGenerator;
import com.manager.payments.model.exceptions.SubscriptionNotFoundException;
import com.manager.payments.model.subscriptions.Subscription;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Optional;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class FindSubscriptionUseCaseTest {

    @Mock
    private SubscriptionRepository subscriptionRepository;

    @InjectMocks
    private FindSubscriptionService findSubscriptionUseCase;

    @Test
    void shouldFindSubscriptionById() {
        Subscription subscription = SubscriptionGenerator.subscription().build();
        when(subscriptionRepository.findById(subscription.id())).thenReturn(Optional.of(subscription));

        assertThat(findSubscriptionUseCase.findById(subscription.id())).isEqualTo(subscription);
    }

    @Test
    void shouldFailWhenSubscriptionDoesNotExist() {
        UUID subscriptionId = UUID.randomUUID();
        when(subscriptionRepository.findById(subscriptionId)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> findSubscriptionUseCase.findById(subscriptionId))
                .isInstanceOf(SubscriptionNotFoundException.class)
                .hasMessageContaining(subscriptionId.toString());
    }
}
