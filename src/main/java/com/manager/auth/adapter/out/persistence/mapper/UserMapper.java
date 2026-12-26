package com.manager.auth.adapter.out.persistence.mapper;

import com.manager.auth.adapter.in.rest.dto.models.UserDto;
import com.manager.auth.adapter.out.persistence.users.UserJpaEntity;
import com.manager.auth.model.users.User;
import com.manager.payments.adapter.out.persistence.players.PlayerMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Function;

@Component
@RequiredArgsConstructor
public class UserMapper {

    private final UserVerificationMapper userVerificationMapper;
    private final PlayerMapper playerMapper;

    public User toUser(UserJpaEntity userJpaEntity) {
        if (userJpaEntity == null) {
            return null;
        }

        return User.builder()
                .id(userJpaEntity.getId())
                .email(userJpaEntity.getEmail())
                .password(userJpaEntity.getPassword())
                .name(userJpaEntity.getName())
                .surname(userJpaEntity.getSurname())
                .lastLogIn(userJpaEntity.getLastLogIn())
                .role(userJpaEntity.getRole())
                .enabled(userJpaEntity.isEnabled())
                .verification(userVerificationMapper.toUserVerification(userJpaEntity.getVerification()))
                .createdAt(userJpaEntity.getCreatedAt())
                .updatedAt(userJpaEntity.getUpdatedAt())
                .players(mapList(userJpaEntity.getPlayers(), playerMapper::toPlayer))
                .version(userJpaEntity.getVersion())
                .build();
    }

    public UserJpaEntity toUserJpaEntity(User user) {
        if (user == null) {
            return null;
        }

        UserJpaEntity userJpaEntity = new UserJpaEntity();

        userJpaEntity.setVersion(user.version());
        userJpaEntity.setId(user.id());
        userJpaEntity.setEmail(user.email());
        userJpaEntity.setPassword(user.password());
        userJpaEntity.setName(user.name());
        userJpaEntity.setSurname(user.surname());
        userJpaEntity.setLastLogIn(user.lastLogIn());
        userJpaEntity.setRole(user.role());
        userJpaEntity.setEnabled(user.enabled());
        userJpaEntity.setCreatedAt(user.createdAt());
        userJpaEntity.setUpdatedAt(user.updatedAt());
        userJpaEntity.setPlayers(mapList(user.players(), playerMapper::toPlayerJpaEntity));
        userJpaEntity.setVerification(userVerificationMapper.toUserVerificationJpaEntity(user.verification()));

        if (userJpaEntity.getVerification() != null) {
            userJpaEntity.getVerification().setUser(userJpaEntity);
        }

        return userJpaEntity;
    }

    public UserDto toUserDto(User user) {
        if (user == null) {
            return null;
        }

        return new UserDto(
                user.id(),
                user.email(),
                user.name(),
                user.surname(),
                user.role(),
                user.enabled(),
                user.lastLogIn(),
                mapList(user.players(), playerMapper::toPlayerDto)
        );
    }

    private static <S, T> List<T> mapList(List<S> source, Function<S, T> mapper) {
        if (source == null) {
            return null;
        }

        List<T> target = new ArrayList<>(source.size());
        for (S element : source) {
            target.add(mapper.apply(element));
        }
        return target;
    }
}
