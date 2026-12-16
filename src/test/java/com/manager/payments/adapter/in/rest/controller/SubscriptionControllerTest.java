package com.manager.payments.adapter.in.rest.controller;

import com.manager.payments.application.port.in.players.SubscribePlayerToPaymentUseCase;
import com.manager.payments.generator.SubscriptionGenerator;
import com.manager.payments.model.exceptions.InvalidSubscriptionEndDateException;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.authority.AuthorityUtils;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.ResultActions;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.web.context.WebApplicationContext;

import java.time.LocalDate;
import java.util.UUID;

import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@ActiveProfiles("test")
class SubscriptionControllerTest {

    private static final UUID PLAYER_ID = UUID.randomUUID();
    private static final UUID PAYMENT_ID = UUID.randomUUID();
    private static final LocalDate END_DATE = LocalDate.of(2027, 3, 31);

    @Autowired
    private WebApplicationContext context;

    @MockitoBean
    private SubscribePlayerToPaymentUseCase subscribePlayerToPaymentUseCase;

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
    void shouldCreateSubscriptionWithEndDate() throws Exception {
        when(subscribePlayerToPaymentUseCase.subscribe(PLAYER_ID, PAYMENT_ID, END_DATE))
                .thenReturn(SubscriptionGenerator.subscription().endDate(END_DATE).build());

        createSubscription("""
                {"playerId": "%s", "paymentId": "%s", "endDate": "2027-03-31"}""".formatted(PLAYER_ID, PAYMENT_ID))
                .andExpect(status().isCreated())
                .andExpect(header().string("Location", "/v1/players/" + PLAYER_ID + "/payments"))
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
                .thenThrow(InvalidSubscriptionEndDateException.afterPaymentEndDate(END_DATE, END_DATE.minusDays(1)));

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

    private ResultActions createSubscription(String body) throws Exception {
        return mockMvc.perform(post("/v1/subscriptions").contentType(MediaType.APPLICATION_JSON).content(body));
    }

    private static void authenticateAs(String authority) {
        SecurityContextHolder.getContext().setAuthentication(UsernamePasswordAuthenticationToken.authenticated(
                "user", null, AuthorityUtils.createAuthorityList(authority)));
    }
}
