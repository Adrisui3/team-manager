package com.manager.auth.adapter.out.persistence.mapper;

import com.manager.auth.adapter.in.rest.dto.models.UserDto;
import com.manager.auth.adapter.out.persistence.users.UserJpaEntity;
import com.manager.auth.adapter.out.persistence.users.UserVerificationJpaEntity;
import com.manager.auth.generator.UserGenerator;
import com.manager.auth.generator.UserJpaEntityGenerator;
import com.manager.auth.generator.UserVerificationGenerator;
import com.manager.auth.generator.UserVerificationJpaEntityGenerator;
import com.manager.auth.model.roles.Role;
import com.manager.auth.model.users.User;
import com.manager.payments.adapter.in.rest.dto.models.PlayerDto;
import com.manager.payments.adapter.out.persistence.players.PlayerMapper;
import com.manager.payments.generator.PlayerGenerator;
import com.manager.payments.generator.PlayerJpaEntityGenerator;
import com.manager.payments.model.players.Category;
import com.manager.payments.model.players.PlayerGender;
import com.manager.payments.model.players.PlayerStatus;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

import static org.assertj.core.api.AssertionsForClassTypes.assertThat;

class UserMapperTest {

    private static final UUID ID = UUID.fromString("11111111-1111-1111-1111-111111111111");
    private static final UUID PLAYER_ID = UUID.fromString("22222222-2222-2222-2222-222222222222");
    private static final UUID VERIFICATION_ID = UUID.fromString("33333333-3333-3333-3333-333333333333");
    private static final LocalDateTime DATE_TIME = LocalDateTime.of(2026, 1, 1, 10, 0);

    private final UserMapper mapper = new UserMapper(new UserVerificationMapper(), new PlayerMapper());

    @Test
    void shouldMapJpaEntityToUser() {
        //given
        UserJpaEntity userJpaEntity = UserJpaEntityGenerator.userJpaEntity()
                .id(ID)
                .password("password")
                .lastLogIn(DATE_TIME)
                .verification(UserVerificationJpaEntityGenerator.userVerificationJpaEntity()
                        .id(VERIFICATION_ID)
                        .expirationDate(DATE_TIME)
                        .user(UserJpaEntityGenerator.userJpaEntity().id(ID).build())
                        .build())
                .players(List.of(PlayerJpaEntityGenerator.playerJpaEntity()
                        .id(PLAYER_ID)
                        .userId(ID)
                        .createdAt(DATE_TIME)
                        .updatedAt(DATE_TIME)
                        .build()))
                .createdAt(DATE_TIME)
                .updatedAt(DATE_TIME)
                .build();
        User expected = UserGenerator.user()
                .id(ID)
                .password("password")
                .lastLogIn(DATE_TIME)
                .verification(UserVerificationGenerator.userVerification()
                        .id(VERIFICATION_ID)
                        .expirationDate(DATE_TIME)
                        .userId(ID)
                        .build())
                .players(List.of(PlayerGenerator.player()
                        .id(PLAYER_ID)
                        .userId(ID)
                        .createdAt(DATE_TIME)
                        .updatedAt(DATE_TIME)
                        .build()))
                .createdAt(DATE_TIME)
                .updatedAt(DATE_TIME)
                .build();

        //when
        User user = mapper.toUser(userJpaEntity);

        //then
        assertThat(user).isEqualTo(expected);
    }

    @Test
    void shouldMapUserToJpaEntityLinkingVerificationToUser() {
        //given
        User user = UserGenerator.user()
                .id(ID)
                .password("password")
                .lastLogIn(DATE_TIME)
                .verification(UserVerificationGenerator.userVerification()
                        .id(VERIFICATION_ID)
                        .expirationDate(DATE_TIME)
                        .userId(ID)
                        .build())
                .players(List.of(PlayerGenerator.player()
                        .id(PLAYER_ID)
                        .userId(ID)
                        .createdAt(DATE_TIME)
                        .updatedAt(DATE_TIME)
                        .build()))
                .createdAt(DATE_TIME)
                .updatedAt(DATE_TIME)
                .build();
        UserVerificationJpaEntity expectedVerification = UserVerificationJpaEntityGenerator.userVerificationJpaEntity()
                .id(VERIFICATION_ID)
                .expirationDate(DATE_TIME)
                .build();
        UserJpaEntity expected = UserJpaEntityGenerator.userJpaEntity()
                .id(ID)
                .password("password")
                .lastLogIn(DATE_TIME)
                .verification(expectedVerification)
                .players(List.of(PlayerJpaEntityGenerator.playerJpaEntity()
                        .id(PLAYER_ID)
                        .userId(ID)
                        .createdAt(DATE_TIME)
                        .updatedAt(DATE_TIME)
                        .build()))
                .createdAt(DATE_TIME)
                .updatedAt(DATE_TIME)
                .build();
        expectedVerification.setUser(expected);

        //when
        UserJpaEntity userJpaEntity = mapper.toUserJpaEntity(user);

        //then
        assertThat(userJpaEntity)
                .usingRecursiveComparison()
                .isEqualTo(expected);
        assertThat(userJpaEntity.getVerification().getUser()).isSameAs(userJpaEntity);
    }

    @Test
    void shouldMapUserToJpaEntityWithoutVerification() {
        //given
        User user = UserGenerator.user()
                .id(ID)
                .createdAt(DATE_TIME)
                .updatedAt(DATE_TIME)
                .build();
        UserJpaEntity expected = UserJpaEntityGenerator.userJpaEntity()
                .id(ID)
                .createdAt(DATE_TIME)
                .updatedAt(DATE_TIME)
                .build();

        //when
        UserJpaEntity userJpaEntity = mapper.toUserJpaEntity(user);

        //then
        assertThat(userJpaEntity)
                .usingRecursiveComparison()
                .isEqualTo(expected);
    }

    @Test
    void shouldMapUserToDto() {
        //given
        User user = UserGenerator.user()
                .id(ID)
                .lastLogIn(DATE_TIME)
                .players(List.of(PlayerGenerator.player()
                        .id(PLAYER_ID)
                        .userId(ID)
                        .build()))
                .build();
        UserDto expected = new UserDto(ID, "user@test.com", "John", "Doe", Role.ADMIN, true, DATE_TIME,
                List.of(new PlayerDto(PLAYER_ID, "12345678", "John", "Doe", "player@test.com", null,
                        LocalDate.of(2000, 1, 1), Category.SENIOR, PlayerStatus.ENABLED, PlayerGender.MASCULINO,
                        "999999999", null, ID)));

        //when
        UserDto userDto = mapper.toUserDto(user);

        //then
        assertThat(userDto).isEqualTo(expected);
    }

    @Test
    void shouldKeepPlayersNullWhenUserHasNoPlayers() {
        //given
        User user = UserGenerator.user()
                .id(ID)
                .lastLogIn(DATE_TIME)
                .build();
        UserDto expected = new UserDto(ID, "user@test.com", "John", "Doe", Role.ADMIN, true, DATE_TIME, null);

        //when
        UserDto userDto = mapper.toUserDto(user);

        //then
        assertThat(userDto).isEqualTo(expected);
    }

    @Test
    void shouldReturnNullWhenJpaEntityIsNull() {
        //given - when - then
        assertThat(mapper.toUser(null)).isNull();
    }

    @Test
    void shouldReturnNullWhenUserIsNullForJpaEntity() {
        //given - when - then
        assertThat(mapper.toUserJpaEntity(null)).isNull();
    }

    @Test
    void shouldReturnNullWhenUserIsNullForDto() {
        //given - when - then
        assertThat(mapper.toUserDto(null)).isNull();
    }
}
