package com.manager.payments.adapter.out.persistence.assignments;

import com.manager.payments.adapter.in.rest.dto.models.PaymentDto;
import com.manager.payments.adapter.in.rest.dto.models.PlayerDto;
import com.manager.payments.adapter.in.rest.dto.models.PlayerPaymentAssignmentDto;
import com.manager.payments.adapter.out.persistence.payments.PaymentMapper;
import com.manager.payments.adapter.out.persistence.players.PlayerMapper;
import com.manager.payments.generator.PaymentGenerator;
import com.manager.payments.generator.PaymentJpaEntityGenerator;
import com.manager.payments.generator.PlayerGenerator;
import com.manager.payments.generator.PlayerJpaEntityGenerator;
import com.manager.payments.generator.PlayerPaymentAssignmentGenerator;
import com.manager.payments.generator.PlayerPaymentAssignmentJpaEntityGenerator;
import com.manager.payments.model.assignments.PlayerPaymentAssignment;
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

class PlayerPaymentAssignmentMapperTest {

    private static final UUID ID = UUID.fromString("11111111-1111-1111-1111-111111111111");
    private static final UUID PLAYER_ID = UUID.fromString("22222222-2222-2222-2222-222222222222");
    private static final UUID PAYMENT_ID = UUID.fromString("33333333-3333-3333-3333-333333333333");
    private static final LocalDateTime DATE_TIME = LocalDateTime.of(2026, 1, 1, 10, 0);

    private final PlayerPaymentAssignmentMapper mapper =
            new PlayerPaymentAssignmentMapper(new PlayerMapper(), new PaymentMapper());

    @Test
    void shouldMapJpaEntityToPlayerPaymentAssignment() {
        //given
        PlayerPaymentAssignmentJpaEntity entity = PlayerPaymentAssignmentJpaEntityGenerator.playerPaymentAssignmentJpaEntity()
                .id(ID)
                .player(PlayerJpaEntityGenerator.playerJpaEntity().id(PLAYER_ID).createdAt(DATE_TIME).updatedAt(DATE_TIME).build())
                .payment(PaymentJpaEntityGenerator.paymentJpaEntity().id(PAYMENT_ID).createdAt(DATE_TIME).updatedAt(DATE_TIME).build())
                .build();
        PlayerPaymentAssignment expected = PlayerPaymentAssignmentGenerator.playerPaymentAssignment()
                .id(ID)
                .player(PlayerGenerator.player().id(PLAYER_ID).createdAt(DATE_TIME).updatedAt(DATE_TIME).build())
                .payment(PaymentGenerator.payment().id(PAYMENT_ID).createdAt(DATE_TIME).updatedAt(DATE_TIME).build())
                .build();

        //when
        PlayerPaymentAssignment playerPaymentAssignment = mapper.toPlayerPaymentAssignment(entity);

        //then
        assertThat(playerPaymentAssignment).isEqualTo(expected);
    }

    @Test
    void shouldMapPlayerPaymentAssignmentToJpaEntity() {
        //given
        PlayerPaymentAssignment playerPaymentAssignment = PlayerPaymentAssignmentGenerator.playerPaymentAssignment()
                .id(ID)
                .player(PlayerGenerator.player().id(PLAYER_ID).createdAt(DATE_TIME).updatedAt(DATE_TIME).build())
                .payment(PaymentGenerator.payment().id(PAYMENT_ID).createdAt(DATE_TIME).updatedAt(DATE_TIME).build())
                .build();
        PlayerPaymentAssignmentJpaEntity expected = PlayerPaymentAssignmentJpaEntityGenerator.playerPaymentAssignmentJpaEntity()
                .id(ID)
                .player(PlayerJpaEntityGenerator.playerJpaEntity().id(PLAYER_ID).createdAt(DATE_TIME).updatedAt(DATE_TIME).build())
                .payment(PaymentJpaEntityGenerator.paymentJpaEntity().id(PAYMENT_ID).createdAt(DATE_TIME).updatedAt(DATE_TIME).build())
                .build();

        //when
        PlayerPaymentAssignmentJpaEntity entity = mapper.toPlayerPaymentAssignmentJpaEntity(playerPaymentAssignment);

        //then
        assertThat(entity)
                .usingRecursiveComparison()
                .isEqualTo(expected);
    }

    @Test
    void shouldMapPlayerPaymentAssignmentToDto() {
        //given
        PlayerPaymentAssignment playerPaymentAssignment = PlayerPaymentAssignmentGenerator.playerPaymentAssignment()
                .id(ID)
                .player(PlayerGenerator.player().id(PLAYER_ID).build())
                .payment(PaymentGenerator.payment().id(PAYMENT_ID).build())
                .build();
        PlayerPaymentAssignmentDto expected = new PlayerPaymentAssignmentDto(ID,
                new PlayerDto(PLAYER_ID, "12345678", "John", "Doe", "player@test.com", null,
                        LocalDate.of(2000, 1, 1), Category.SENIOR, PlayerStatus.ENABLED, PlayerGender.MASCULINO,
                        "999999999", null, null),
                new PaymentDto(PAYMENT_ID, "PAY-001", 50.0, "Monthly Fee", "Monthly membership fee",
                        LocalDate.of(2025, 9, 1), LocalDate.of(2025, 9, 30), Periodicity.MONTHLY,
                        PaymentStatus.ACTIVE));

        //when
        PlayerPaymentAssignmentDto dto = mapper.toPlayerPaymentAssignmentDto(playerPaymentAssignment);

        //then
        assertThat(dto).isEqualTo(expected);
    }

    @Test
    void shouldReturnNullWhenJpaEntityIsNull() {
        //given - when - then
        assertThat(mapper.toPlayerPaymentAssignment(null)).isNull();
    }

    @Test
    void shouldReturnNullWhenPlayerPaymentAssignmentIsNullForJpaEntity() {
        //given - when - then
        assertThat(mapper.toPlayerPaymentAssignmentJpaEntity(null)).isNull();
    }

    @Test
    void shouldReturnNullWhenPlayerPaymentAssignmentIsNullForDto() {
        //given - when - then
        assertThat(mapper.toPlayerPaymentAssignmentDto(null)).isNull();
    }
}
