package com.manager.payments.adapter.out.persistence.players;

import com.manager.payments.adapter.in.rest.dto.models.PlayerDto;
import com.manager.payments.generator.PlayerGenerator;
import com.manager.payments.generator.PlayerJpaEntityGenerator;
import com.manager.payments.model.players.Category;
import com.manager.payments.model.players.Player;
import com.manager.payments.model.players.PlayerGender;
import com.manager.payments.model.players.PlayerStatus;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.UUID;

import static org.assertj.core.api.AssertionsForClassTypes.assertThat;

class PlayerMapperTest {

    private static final UUID ID = UUID.fromString("11111111-1111-1111-1111-111111111111");
    private static final UUID USER_ID = UUID.fromString("22222222-2222-2222-2222-222222222222");
    private static final LocalDateTime DATE_TIME = LocalDateTime.of(2026, 1, 1, 10, 0);

    private final PlayerMapper mapper = new PlayerMapper();

    @Test
    void shouldMapJpaEntityToPlayer() {
        //given
        PlayerJpaEntity playerJpaEntity = PlayerJpaEntityGenerator.playerJpaEntity()
                .id(ID)
                .secondaryEmail("secondary@test.com")
                .secondaryPhoneNumber("888888888")
                .createdAt(DATE_TIME)
                .updatedAt(DATE_TIME)
                .userId(USER_ID)
                .build();
        Player expected = PlayerGenerator.player()
                .id(ID)
                .secondaryEmail("secondary@test.com")
                .secondaryPhoneNumber("888888888")
                .createdAt(DATE_TIME)
                .updatedAt(DATE_TIME)
                .userId(USER_ID)
                .build();

        //when
        Player player = mapper.toPlayer(playerJpaEntity);

        //then
        assertThat(player).isEqualTo(expected);
    }

    @Test
    void shouldMapPlayerToJpaEntity() {
        //given
        Player player = PlayerGenerator.player()
                .id(ID)
                .secondaryEmail("secondary@test.com")
                .secondaryPhoneNumber("888888888")
                .createdAt(DATE_TIME)
                .updatedAt(DATE_TIME)
                .userId(USER_ID)
                .build();
        PlayerJpaEntity expected = PlayerJpaEntityGenerator.playerJpaEntity()
                .id(ID)
                .secondaryEmail("secondary@test.com")
                .secondaryPhoneNumber("888888888")
                .createdAt(DATE_TIME)
                .updatedAt(DATE_TIME)
                .userId(USER_ID)
                .build();

        //when
        PlayerJpaEntity playerJpaEntity = mapper.toPlayerJpaEntity(player);

        //then
        assertThat(playerJpaEntity)
                .usingRecursiveComparison()
                .isEqualTo(expected);
    }

    @Test
    void shouldMapPlayerToDto() {
        //given
        Player player = PlayerGenerator.player()
                .id(ID)
                .secondaryEmail("secondary@test.com")
                .secondaryPhoneNumber("888888888")
                .userId(USER_ID)
                .build();
        PlayerDto expected = new PlayerDto(ID, "12345678", "John", "Doe", "player@test.com", "secondary@test.com",
                LocalDate.of(2000, 1, 1), Category.SENIOR, PlayerStatus.ENABLED, PlayerGender.MASCULINO,
                "999999999", "888888888", USER_ID);

        //when
        PlayerDto playerDto = mapper.toPlayerDto(player);

        //then
        assertThat(playerDto).isEqualTo(expected);
    }

    @Test
    void shouldKeepPlayerDataWhenMappingToJpaEntityAndBack() {
        //given
        Player player = PlayerGenerator.player()
                .secondaryEmail("secondary@test.com")
                .secondaryPhoneNumber("888888888")
                .userId(USER_ID)
                .build();

        //when
        Player mappedPlayer = mapper.toPlayer(mapper.toPlayerJpaEntity(player));

        //then
        assertThat(mappedPlayer).isEqualTo(player);
    }

    @Test
    void shouldReturnNullWhenJpaEntityIsNull() {
        //given - when - then
        assertThat(mapper.toPlayer(null)).isNull();
    }

    @Test
    void shouldReturnNullWhenPlayerIsNullForJpaEntity() {
        //given - when - then
        assertThat(mapper.toPlayerJpaEntity(null)).isNull();
    }

    @Test
    void shouldReturnNullWhenPlayerIsNullForDto() {
        //given - when - then
        assertThat(mapper.toPlayerDto(null)).isNull();
    }
}
