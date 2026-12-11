package com.manager.auth.generator;

import com.manager.auth.model.users.UserVerification;

import java.time.LocalDateTime;
import java.util.UUID;

public final class UserVerificationGenerator {

    private final UserVerification.UserVerificationBuilder builder;

    private UserVerificationGenerator() {
        this.builder = UserVerification.builder();
    }

    public static UserVerificationGenerator userVerification() {
        UserVerificationGenerator generator = new UserVerificationGenerator();
        generator.id(UUID.randomUUID());
        generator.expirationDate(LocalDateTime.now().plusDays(1));
        generator.verificationCode("1234");
        return generator;
    }

    public UserVerificationGenerator id(UUID id) {
        builder.id(id);
        return this;
    }

    public UserVerificationGenerator expirationDate(LocalDateTime expirationDate) {
        builder.expirationDate(expirationDate);
        return this;
    }

    public UserVerificationGenerator verificationCode(String verificationCode) {
        builder.verificationCode(verificationCode);
        return this;
    }

    public UserVerificationGenerator userId(UUID userId) {
        builder.userId(userId);
        return this;
    }

    public UserVerification build() {
        return builder.build();
    }
}
