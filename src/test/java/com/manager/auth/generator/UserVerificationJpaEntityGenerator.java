package com.manager.auth.generator;

import com.manager.auth.adapter.out.persistence.users.UserJpaEntity;
import com.manager.auth.adapter.out.persistence.users.UserVerificationJpaEntity;

import java.time.LocalDateTime;
import java.util.UUID;

public final class UserVerificationJpaEntityGenerator {

    private final UserVerificationJpaEntity entity;

    private UserVerificationJpaEntityGenerator() {
        this.entity = new UserVerificationJpaEntity();
    }

    public static UserVerificationJpaEntityGenerator userVerificationJpaEntity() {
        UserVerificationJpaEntityGenerator generator = new UserVerificationJpaEntityGenerator();
        generator.id(UUID.randomUUID());
        generator.expirationDate(LocalDateTime.now().plusDays(1));
        generator.verificationCode("1234");
        return generator;
    }

    public UserVerificationJpaEntityGenerator id(UUID id) {
        entity.setId(id);
        return this;
    }

    public UserVerificationJpaEntityGenerator user(UserJpaEntity user) {
        entity.setUser(user);
        return this;
    }

    public UserVerificationJpaEntityGenerator expirationDate(LocalDateTime expirationDate) {
        entity.setExpirationDate(expirationDate);
        return this;
    }

    public UserVerificationJpaEntityGenerator verificationCode(String verificationCode) {
        entity.setVerificationCode(verificationCode);
        return this;
    }

    public UserVerificationJpaEntity build() {
        return entity;
    }
}
