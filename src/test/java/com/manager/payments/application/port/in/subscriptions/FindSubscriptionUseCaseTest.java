package com.manager.payments.application.port.in.subscriptions;

import com.manager.payments.application.port.out.PlayerRepository;
import com.manager.payments.application.port.out.SubscriptionRepository;
import com.manager.payments.application.service.subscriptions.FindSubscriptionService;
import com.manager.payments.generator.SubscriptionGenerator;
import com.manager.payments.model.exceptions.PlayerNotFoundException;
import com.manager.payments.model.exceptions.SubscriptionNotFoundException;
import com.manager.payments.model.subscriptions.Subscription;
import com.manager.payments.model.subscriptions.SubscriptionStatus;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class FindSubscriptionUseCaseTest {

    @Mock
    private SubscriptionRepository subscriptionRepository;

    @Mock
    private PlayerRepository playerRepository;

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

    @Test
    void shouldFindSubscriptionsOfAPlayerByStatus() {
        UUID playerId = UUID.randomUUID();
        Pageable pageable = PageRequest.of(0, 10);
        Page<Subscription> subscriptions = new PageImpl<>(List.of(SubscriptionGenerator.subscription().build()));
        when(playerRepository.existsById(playerId)).thenReturn(true);
        when(subscriptionRepository.findAllByPlayerId(playerId, SubscriptionStatus.ACTIVE, pageable))
                .thenReturn(subscriptions);

        assertThat(findSubscriptionUseCase.findByPlayerIdAndStatus(playerId, SubscriptionStatus.ACTIVE, pageable))
                .isEqualTo(subscriptions);
    }

    @Test
    void shouldFailToFindSubscriptionsWhenPlayerDoesNotExist() {
        UUID playerId = UUID.randomUUID();

        assertThatThrownBy(() -> findSubscriptionUseCase.findByPlayerIdAndStatus(playerId, null,
                PageRequest.of(0, 10))).isInstanceOf(PlayerNotFoundException.class);
        verifyNoInteractions(subscriptionRepository);
    }
}
