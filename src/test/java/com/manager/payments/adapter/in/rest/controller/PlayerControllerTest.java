package com.manager.payments.adapter.in.rest.controller;

import com.manager.auth.adapter.in.security.SecurityUserDetails;
import com.manager.auth.generator.UserGenerator;
import com.manager.auth.model.roles.Role;
import com.manager.payments.application.port.in.subscriptions.FindSubscriptionUseCase;
import com.manager.payments.generator.PlayerGenerator;
import com.manager.payments.generator.SubscriptionGenerator;
import com.manager.payments.model.exceptions.PlayerNotFoundException;
import com.manager.payments.model.players.Player;
import com.manager.payments.model.subscriptions.Subscription;
import com.manager.payments.model.subscriptions.SubscriptionStatus;
import com.manager.shared.IntegrationTest;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.web.context.WebApplicationContext;

import java.util.List;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.ArgumentMatchers.isNull;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@IntegrationTest
class PlayerControllerTest {

    private static final String SUBSCRIPTIONS_URL = "/v1/players/{playerId}/subscriptions";

    private final Player player = PlayerGenerator.player().id(UUID.randomUUID()).build();

    @Autowired
    private WebApplicationContext context;

    @MockitoBean
    private FindSubscriptionUseCase findSubscriptionUseCase;

    private MockMvc mockMvc;

    @BeforeEach
    void setUp() {
        mockMvc = MockMvcBuilders.webAppContextSetup(context).build();
        authenticateAs(Role.ADMIN);
    }

    @AfterEach
    void tearDown() {
        SecurityContextHolder.clearContext();
    }

    @Test
    void shouldGetPlayerSubscriptionsByStatus() throws Exception {
        Subscription subscription = SubscriptionGenerator.subscription().player(player).build();
        when(findSubscriptionUseCase.findByPlayerIdAndStatus(eq(player.id()), eq(SubscriptionStatus.ACTIVE), any()))
                .thenReturn(new PageImpl<>(List.of(subscription)));

        mockMvc.perform(get(SUBSCRIPTIONS_URL, player.id()).param("status", "ACTIVE"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.totalElements").value(1))
                .andExpect(jsonPath("$.items[0].id").value(subscription.id().toString()))
                .andExpect(jsonPath("$.items[0].status").value("ACTIVE"));
    }

    @Test
    void shouldSortPlayerSubscriptionsByNewestFirstByDefault() throws Exception {
        givenNoSubscriptions();

        mockMvc.perform(get(SUBSCRIPTIONS_URL, player.id())).andExpect(status().isOk());

        assertThat(requestedSort()).isEqualTo(Sort.by(Sort.Direction.DESC, "startDate", "id"));
    }

    @Test
    void shouldSortPlayerSubscriptionsByTheRequestedOrder() throws Exception {
        givenNoSubscriptions();

        mockMvc.perform(get(SUBSCRIPTIONS_URL, player.id()).param("sort", "endDate,asc"))
                .andExpect(status().isOk());

        assertThat(requestedSort()).isEqualTo(Sort.by(Sort.Direction.ASC, "endDate"));
    }

    @Test
    void shouldReturnNotFoundWhenPlayerDoesNotExist() throws Exception {
        when(findSubscriptionUseCase.findByPlayerIdAndStatus(eq(player.id()), isNull(), any()))
                .thenThrow(PlayerNotFoundException.byId(player.id()));

        mockMvc.perform(get(SUBSCRIPTIONS_URL, player.id())).andExpect(status().isNotFound());
    }

    @Test
    void shouldReturnBadRequestWhenStatusIsUnknown() throws Exception {
        mockMvc.perform(get(SUBSCRIPTIONS_URL, player.id()).param("status", "UNKNOWN"))
                .andExpect(status().isBadRequest());

        verifyNoInteractions(findSubscriptionUseCase);
    }

    @Test
    void shouldAllowPlayersToGetTheirOwnSubscriptions() throws Exception {
        authenticateAs(Role.PLAYER, player);
        givenNoSubscriptions();

        mockMvc.perform(get(SUBSCRIPTIONS_URL, player.id()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.items").isEmpty());
    }

    @Test
    void shouldForbidPlayersToGetSubscriptionsOfOthers() throws Exception {
        authenticateAs(Role.PLAYER, player);

        mockMvc.perform(get(SUBSCRIPTIONS_URL, UUID.randomUUID())).andExpect(status().isForbidden());

        verifyNoInteractions(findSubscriptionUseCase);
    }

    private void givenNoSubscriptions() {
        when(findSubscriptionUseCase.findByPlayerIdAndStatus(eq(player.id()), isNull(), any()))
                .thenReturn(Page.empty());
    }

    private Sort requestedSort() {
        ArgumentCaptor<Pageable> pageable = ArgumentCaptor.forClass(Pageable.class);
        verify(findSubscriptionUseCase).findByPlayerIdAndStatus(eq(player.id()), isNull(), pageable.capture());
        return pageable.getValue().getSort();
    }

    private static void authenticateAs(Role role, Player... players) {
        SecurityUserDetails userDetails = new SecurityUserDetails(UserGenerator.user().role(role)
                .players(List.of(players)).build());
        SecurityContextHolder.getContext().setAuthentication(UsernamePasswordAuthenticationToken.authenticated(
                userDetails, null, userDetails.getAuthorities()));
    }
}
