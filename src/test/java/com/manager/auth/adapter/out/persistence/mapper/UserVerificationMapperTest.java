package com.manager.auth.adapter.out.persistence.mapper;

import com.manager.auth.adapter.out.persistence.users.UserVerificationJpaEntity;
import com.manager.auth.generator.UserJpaEntityGenerator;
import com.manager.auth.generator.UserVerificationGenerator;
import com.manager.auth.generator.UserVerificationJpaEntityGenerator;
import com.manager.auth.model.users.UserVerification;
import org.junit.jupiter.api.Test;

import java.time.LocalDateTime;
import java.util.UUID;

import static org.assertj.core.api.AssertionsForClassTypes.assertThat;

class UserVerificationMapperTest {

    private static final UUID ID = UUID.fromString("11111111-1111-1111-1111-111111111111");
    private static final UUID USER_ID = UUID.fromString("22222222-2222-2222-2222-222222222222");
    private static final LocalDateTime DATE_TIME = LocalDateTime.of(2026, 1, 1, 10, 0);

    private final UserVerificationMapper mapper = new UserVerificationMapper();

    @Test
    void shouldMapJpaEntityToUserVerification() {
        //given
        UserVerificationJpaEntity userVerificationJpaEntity = UserVerificationJpaEntityGenerator.userVerificationJpaEntity()
                .id(ID)
                .expirationDate(DATE_TIME)
                .user(UserJpaEntityGenerator.userJpaEntity().id(USER_ID).build())
                .build();
        UserVerification expected = UserVerificationGenerator.userVerification()
                .id(ID)
                .expirationDate(DATE_TIME)
                .userId(USER_ID)
                .build();

        //when
        UserVerification userVerification = mapper.toUserVerification(userVerificationJpaEntity);

        //then
        assertThat(userVerification).isEqualTo(expected);
    }

    @Test
    void shouldMapUserIdToNullWhenJpaEntityHasNoUser() {
        //given
        UserVerificationJpaEntity userVerificationJpaEntity = UserVerificationJpaEntityGenerator.userVerificationJpaEntity()
                .id(ID)
                .expirationDate(DATE_TIME)
                .build();
        UserVerification expected = UserVerificationGenerator.userVerification()
                .id(ID)
                .expirationDate(DATE_TIME)
                .build();

        //when
        UserVerification userVerification = mapper.toUserVerification(userVerificationJpaEntity);

        //then
        assertThat(userVerification).isEqualTo(expected);
    }

    @Test
    void shouldMapUserVerificationToJpaEntityWithoutUser() {
        //given
        UserVerification userVerification = UserVerificationGenerator.userVerification()
                .id(ID)
                .expirationDate(DATE_TIME)
                .userId(USER_ID)
                .build();
        UserVerificationJpaEntity expected = UserVerificationJpaEntityGenerator.userVerificationJpaEntity()
                .id(ID)
                .expirationDate(DATE_TIME)
                .build();

        //when
        UserVerificationJpaEntity userVerificationJpaEntity = mapper.toUserVerificationJpaEntity(userVerification);

        //then
        assertThat(userVerificationJpaEntity)
                .usingRecursiveComparison()
                .isEqualTo(expected);
    }

    @Test
    void shouldReturnNullWhenJpaEntityIsNull() {
        //given - when - then
        assertThat(mapper.toUserVerification(null)).isNull();
    }

    @Test
    void shouldReturnNullWhenUserVerificationIsNull() {
        //given - when - then
        assertThat(mapper.toUserVerificationJpaEntity(null)).isNull();
    }
}
