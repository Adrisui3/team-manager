package com.manager.payments.adapter.in.rest.controller;

import com.manager.payments.application.port.in.subscriptions.CancelSubscriptionUseCase;
import com.manager.payments.application.port.in.subscriptions.FindSubscriptionUseCase;
import com.manager.payments.application.port.in.subscriptions.SubscribePlayerToPaymentUseCase;
import com.manager.payments.generator.SubscriptionGenerator;
import com.manager.payments.model.exceptions.InvalidSubscriptionEndDateException;
import com.manager.payments.model.exceptions.SubscriptionNotActiveException;
import com.manager.payments.model.exceptions.SubscriptionNotFoundException;
import com.manager.payments.model.subscriptions.Subscription;
import com.manager.payments.model.subscriptions.SubscriptionStatus;
import com.manager.shared.IntegrationTest;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.MediaType;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.authority.AuthorityUtils;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.ResultActions;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.web.context.WebApplicationContext;

import java.time.LocalDate;
import java.util.UUID;

import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@IntegrationTest
class SubscriptionControllerTest {

    private static final UUID PLAYER_ID = UUID.randomUUID();
    private static final UUID PAYMENT_ID = UUID.randomUUID();
    private static final LocalDate END_DATE = LocalDate.of(2027, 3, 31);

    @Autowired
    private WebApplicationContext context;

    @MockitoBean
    private SubscribePlayerToPaymentUseCase subscribePlayerToPaymentUseCase;

    @MockitoBean
    private FindSubscriptionUseCase findSubscriptionUseCase;

    @MockitoBean
    private CancelSubscriptionUseCase cancelSubscriptionUseCase;

    private MockMvc mockMvc;

    @BeforeEach
    void setUp() {
        mockMvc = MockMvcBuilders.webAppContextSetup(context).build();
        authenticateAs("ROLE_ADMIN");
    }

    @AfterEach
    void tearDown() {
        SecurityContextHolder.clearContext();
    }

    @Test
    void shouldGetSubscription() throws Exception {
        Subscription subscription = SubscriptionGenerator.subscription().status(SubscriptionStatus.CANCELLED).build();
        when(findSubscriptionUseCase.findById(subscription.id())).thenReturn(subscription);

        mockMvc.perform(get("/v1/subscriptions/{subscriptionId}", subscription.id()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.id").value(subscription.id().toString()))
                .andExpect(jsonPath("$.data.status").value("CANCELLED"));
    }

    @Test
    void shouldReturnNotFoundWhenSubscriptionDoesNotExist() throws Exception {
        UUID subscriptionId = UUID.randomUUID();
        when(findSubscriptionUseCase.findById(subscriptionId))
                .thenThrow(SubscriptionNotFoundException.byId(subscriptionId));

        mockMvc.perform(get("/v1/subscriptions/{subscriptionId}", subscriptionId))
                .andExpect(status().isNotFound());
    }

    @Test
    void shouldReturnBadRequestWhenSubscriptionIdIsMalformed() throws Exception {
        mockMvc.perform(get("/v1/subscriptions/{subscriptionId}", "not-a-uuid"))
                .andExpect(status().isBadRequest());

        verifyNoInteractions(findSubscriptionUseCase);
    }

    @Test
    void shouldForbidGettingSubscriptionToUsersThatAreNeitherAdminNorCoach() throws Exception {
        authenticateAs("ROLE_OTHER");

        mockMvc.perform(get("/v1/subscriptions/{subscriptionId}", UUID.randomUUID()))
                .andExpect(status().isForbidden());

        verifyNoInteractions(findSubscriptionUseCase);
    }

    @Test
    void shouldCreateSubscriptionWithEndDate() throws Exception {
        Subscription subscription = SubscriptionGenerator.subscription().endDate(END_DATE).build();
        when(subscribePlayerToPaymentUseCase.subscribe(PLAYER_ID, PAYMENT_ID, END_DATE)).thenReturn(subscription);

        createSubscription("""
                {"playerId": "%s", "paymentId": "%s", "endDate": "2027-03-31"}""".formatted(PLAYER_ID, PAYMENT_ID))
                .andExpect(status().isCreated())
                .andExpect(header().string("Location", "/v1/subscriptions/" + subscription.id()))
                .andExpect(jsonPath("$.data.endDate").value("2027-03-31"));
    }

    @Test
    void shouldCreateSubscriptionWithoutEndDate() throws Exception {
        when(subscribePlayerToPaymentUseCase.subscribe(PLAYER_ID, PAYMENT_ID, null))
                .thenReturn(SubscriptionGenerator.subscription().build());

        createSubscription("""
                {"playerId": "%s", "paymentId": "%s"}""".formatted(PLAYER_ID, PAYMENT_ID))
                .andExpect(status().isCreated());
    }

    @Test
    void shouldReturnBadRequestWhenAnIdIsMissing() throws Exception {
        createSubscription("""
                {"playerId": "%s"}""".formatted(PLAYER_ID))
                .andExpect(status().isBadRequest());

        createSubscription("""
                {"paymentId": "%s"}""".formatted(PAYMENT_ID))
                .andExpect(status().isBadRequest());

        verifyNoInteractions(subscribePlayerToPaymentUseCase);
    }

    @Test
    void shouldReturnBadRequestWhenEndDateIsInvalid() throws Exception {
        when(subscribePlayerToPaymentUseCase.subscribe(PLAYER_ID, PAYMENT_ID, END_DATE))
                .thenThrow(InvalidSubscriptionEndDateException.beforeStartDate(END_DATE, END_DATE.plusDays(1)));

        createSubscription("""
                {"playerId": "%s", "paymentId": "%s", "endDate": "2027-03-31"}""".formatted(PLAYER_ID, PAYMENT_ID))
                .andExpect(status().isBadRequest());
    }

    @Test
    void shouldForbidUsersThatAreNeitherAdminNorCoach() throws Exception {
        authenticateAs("ROLE_OTHER");

        createSubscription("""
                {"playerId": "%s", "paymentId": "%s"}""".formatted(PLAYER_ID, PAYMENT_ID))
                .andExpect(status().isForbidden());

        verifyNoInteractions(subscribePlayerToPaymentUseCase);
    }

    @Test
    void shouldCancelSubscription() throws Exception {
        Subscription cancelled = SubscriptionGenerator.subscription()
                .status(SubscriptionStatus.CANCELLED)
                .endDate(END_DATE)
                .build();
        when(cancelSubscriptionUseCase.cancel(cancelled.id())).thenReturn(cancelled);

        mockMvc.perform(delete("/v1/subscriptions/{subscriptionId}", cancelled.id()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.id").value(cancelled.id().toString()))
                .andExpect(jsonPath("$.data.status").value("CANCELLED"))
                .andExpect(jsonPath("$.data.endDate").value("2027-03-31"));
    }

    @Test
    void shouldReturnNotFoundWhenSubscriptionToCancelDoesNotExist() throws Exception {
        UUID subscriptionId = UUID.randomUUID();
        when(cancelSubscriptionUseCase.cancel(subscriptionId))
                .thenThrow(SubscriptionNotFoundException.byId(subscriptionId));

        mockMvc.perform(delete("/v1/subscriptions/{subscriptionId}", subscriptionId))
                .andExpect(status().isNotFound());
    }

    @Test
    void shouldReturnConflictWhenSubscriptionToCancelIsNotActive() throws Exception {
        UUID subscriptionId = UUID.randomUUID();
        when(cancelSubscriptionUseCase.cancel(subscriptionId))
                .thenThrow(new SubscriptionNotActiveException(subscriptionId, SubscriptionStatus.ENDED));

        mockMvc.perform(delete("/v1/subscriptions/{subscriptionId}", subscriptionId))
                .andExpect(status().isConflict());
    }

    @Test
    void shouldReturnBadRequestWhenIdOfSubscriptionToCancelIsMalformed() throws Exception {
        mockMvc.perform(delete("/v1/subscriptions/{subscriptionId}", "not-a-uuid"))
                .andExpect(status().isBadRequest());

        verifyNoInteractions(cancelSubscriptionUseCase);
    }

    @Test
    void shouldForbidCancellingToUsersThatAreNeitherAdminNorCoach() throws Exception {
        authenticateAs("ROLE_OTHER");

        mockMvc.perform(delete("/v1/subscriptions/{subscriptionId}", UUID.randomUUID()))
                .andExpect(status().isForbidden());

        verifyNoInteractions(cancelSubscriptionUseCase);
    }

    private ResultActions createSubscription(String body) throws Exception {
        return mockMvc.perform(post("/v1/subscriptions").contentType(MediaType.APPLICATION_JSON).content(body));
    }

    private static void authenticateAs(String authority) {
        SecurityContextHolder.getContext().setAuthentication(UsernamePasswordAuthenticationToken.authenticated(
                "user", null, AuthorityUtils.createAuthorityList(authority)));
    }
}
