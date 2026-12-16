package com.manager.payments.adapter.out.persistence.subscriptions;

import com.manager.payments.adapter.in.rest.dto.models.PaymentDto;
import com.manager.payments.adapter.in.rest.dto.models.PlayerDto;
import com.manager.payments.adapter.in.rest.dto.models.SubscriptionDto;
import com.manager.payments.adapter.out.persistence.payments.PaymentMapper;
import com.manager.payments.adapter.out.persistence.players.PlayerMapper;
import com.manager.payments.generator.PaymentGenerator;
import com.manager.payments.generator.PaymentJpaEntityGenerator;
import com.manager.payments.generator.PlayerGenerator;
import com.manager.payments.generator.PlayerJpaEntityGenerator;
import com.manager.payments.generator.SubscriptionGenerator;
import com.manager.payments.generator.SubscriptionJpaEntityGenerator;
import com.manager.payments.model.subscriptions.Subscription;
import com.manager.payments.model.subscriptions.SubscriptionStatus;
import com.manager.payments.model.payments.PaymentStatus;
import com.manager.payments.model.payments.Periodicity;
import com.manager.payments.model.players.Category;
import com.manager.payments.model.players.PlayerGender;
import com.manager.payments.model.players.PlayerStatus;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.UUID;

import static org.assertj.core.api.AssertionsForClassTypes.assertThat;

class SubscriptionMapperTest {

    private static final UUID ID = UUID.fromString("11111111-1111-1111-1111-111111111111");
    private static final UUID PLAYER_ID = UUID.fromString("22222222-2222-2222-2222-222222222222");
    private static final UUID PAYMENT_ID = UUID.fromString("33333333-3333-3333-3333-333333333333");
    private static final LocalDateTime DATE_TIME = LocalDateTime.of(2026, 1, 1, 10, 0);
    private static final LocalDate START_DATE = LocalDate.of(2025, 9, 15);
    private static final LocalDate END_DATE = LocalDate.of(2026, 6, 30);
    private static final LocalDate NEXT_BILLING_DATE = LocalDate.of(2025, 10, 1);

    private final SubscriptionMapper mapper =
            new SubscriptionMapper(new PlayerMapper(), new PaymentMapper());

    @Test
    void shouldMapJpaEntityToSubscription() {
        //given
        SubscriptionJpaEntity entity = SubscriptionJpaEntityGenerator.subscriptionJpaEntity()
                .id(ID)
                .player(PlayerJpaEntityGenerator.playerJpaEntity().id(PLAYER_ID).createdAt(DATE_TIME).updatedAt(DATE_TIME).build())
                .payment(PaymentJpaEntityGenerator.paymentJpaEntity().id(PAYMENT_ID).createdAt(DATE_TIME).updatedAt(DATE_TIME).build())
                .status(SubscriptionStatus.ENDED)
                .startDate(START_DATE)
                .endDate(END_DATE)
                .nextBillingDate(NEXT_BILLING_DATE)
                .createdAt(DATE_TIME)
                .updatedAt(DATE_TIME)
                .build();
        Subscription expected = SubscriptionGenerator.subscription()
                .id(ID)
                .player(PlayerGenerator.player().id(PLAYER_ID).createdAt(DATE_TIME).updatedAt(DATE_TIME).build())
                .payment(PaymentGenerator.payment().id(PAYMENT_ID).createdAt(DATE_TIME).updatedAt(DATE_TIME).build())
                .status(SubscriptionStatus.ENDED)
                .startDate(START_DATE)
                .endDate(END_DATE)
                .nextBillingDate(NEXT_BILLING_DATE)
                .createdAt(DATE_TIME)
                .updatedAt(DATE_TIME)
                .build();

        //when
        Subscription subscription = mapper.toSubscription(entity);

        //then
        assertThat(subscription).isEqualTo(expected);
    }

    @Test
    void shouldMapSubscriptionToJpaEntity() {
        //given
        Subscription subscription = SubscriptionGenerator.subscription()
                .id(ID)
                .player(PlayerGenerator.player().id(PLAYER_ID).createdAt(DATE_TIME).updatedAt(DATE_TIME).build())
                .payment(PaymentGenerator.payment().id(PAYMENT_ID).createdAt(DATE_TIME).updatedAt(DATE_TIME).build())
                .status(SubscriptionStatus.ENDED)
                .startDate(START_DATE)
                .endDate(END_DATE)
                .nextBillingDate(NEXT_BILLING_DATE)
                .createdAt(DATE_TIME)
                .updatedAt(DATE_TIME)
                .build();
        SubscriptionJpaEntity expected = SubscriptionJpaEntityGenerator.subscriptionJpaEntity()
                .id(ID)
                .player(PlayerJpaEntityGenerator.playerJpaEntity().id(PLAYER_ID).createdAt(DATE_TIME).updatedAt(DATE_TIME).build())
                .payment(PaymentJpaEntityGenerator.paymentJpaEntity().id(PAYMENT_ID).createdAt(DATE_TIME).updatedAt(DATE_TIME).build())
                .status(SubscriptionStatus.ENDED)
                .startDate(START_DATE)
                .endDate(END_DATE)
                .nextBillingDate(NEXT_BILLING_DATE)
                .createdAt(DATE_TIME)
                .updatedAt(DATE_TIME)
                .build();

        //when
        SubscriptionJpaEntity entity = mapper.toSubscriptionJpaEntity(subscription);

        //then
        assertThat(entity)
                .usingRecursiveComparison()
                .isEqualTo(expected);
    }

    @Test
    void shouldMapSubscriptionToDto() {
        //given
        Subscription subscription = SubscriptionGenerator.subscription()
                .id(ID)
                .player(PlayerGenerator.player().id(PLAYER_ID).build())
                .payment(PaymentGenerator.payment().id(PAYMENT_ID).build())
                .status(SubscriptionStatus.ENDED)
                .startDate(START_DATE)
                .endDate(END_DATE)
                .nextBillingDate(NEXT_BILLING_DATE)
                .createdAt(DATE_TIME)
                .updatedAt(DATE_TIME)
                .build();
        SubscriptionDto expected = new SubscriptionDto(ID,
                new PlayerDto(PLAYER_ID, "12345678", "John", "Doe", "player@test.com", null,
                        LocalDate.of(2000, 1, 1), Category.SENIOR, PlayerStatus.ENABLED, PlayerGender.MASCULINO,
                        "999999999", null, null),
                new PaymentDto(PAYMENT_ID, "PAY-001", 50.0, "Monthly Fee", "Monthly membership fee",
                        LocalDate.of(2025, 9, 1), LocalDate.of(2025, 9, 30), Periodicity.MONTHLY,
                        PaymentStatus.ACTIVE),
                SubscriptionStatus.ENDED, START_DATE, END_DATE, NEXT_BILLING_DATE);

        //when
        SubscriptionDto dto = mapper.toSubscriptionDto(subscription);

        //then
        assertThat(dto).isEqualTo(expected);
    }

    @Test
    void shouldReturnNullWhenJpaEntityIsNull() {
        //given - when - then
        assertThat(mapper.toSubscription(null)).isNull();
    }

    @Test
    void shouldReturnNullWhenSubscriptionIsNullForJpaEntity() {
        //given - when - then
        assertThat(mapper.toSubscriptionJpaEntity(null)).isNull();
    }

    @Test
    void shouldReturnNullWhenSubscriptionIsNullForDto() {
        //given - when - then
        assertThat(mapper.toSubscriptionDto(null)).isNull();
    }
}
