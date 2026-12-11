package com.manager.auth.generator;

import com.manager.auth.adapter.out.persistence.users.UserJpaEntity;
import com.manager.auth.adapter.out.persistence.users.UserVerificationJpaEntity;
import com.manager.auth.model.roles.Role;
import com.manager.payments.adapter.out.persistence.players.PlayerJpaEntity;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

public final class UserJpaEntityGenerator {

    private final UserJpaEntity entity;

    private UserJpaEntityGenerator() {
        this.entity = new UserJpaEntity();
    }

    public static UserJpaEntityGenerator userJpaEntity() {
        UserJpaEntityGenerator generator = new UserJpaEntityGenerator();
        generator.id(UUID.randomUUID());
        generator.email("user@test.com");
        generator.name("John");
        generator.surname("Doe");
        generator.role(Role.ADMIN);
        generator.enabled(true);
        generator.createdAt(LocalDateTime.now());
        generator.updatedAt(LocalDateTime.now());
        return generator;
    }

    public UserJpaEntityGenerator id(UUID id) {
        entity.setId(id);
        return this;
    }

    public UserJpaEntityGenerator email(String email) {
        entity.setEmail(email);
        return this;
    }

    public UserJpaEntityGenerator password(String password) {
        entity.setPassword(password);
        return this;
    }

    public UserJpaEntityGenerator name(String name) {
        entity.setName(name);
        return this;
    }

    public UserJpaEntityGenerator surname(String surname) {
        entity.setSurname(surname);
        return this;
    }

    public UserJpaEntityGenerator lastLogIn(LocalDateTime lastLogIn) {
        entity.setLastLogIn(lastLogIn);
        return this;
    }

    public UserJpaEntityGenerator role(Role role) {
        entity.setRole(role);
        return this;
    }

    public UserJpaEntityGenerator enabled(boolean enabled) {
        entity.setEnabled(enabled);
        return this;
    }

    public UserJpaEntityGenerator verification(UserVerificationJpaEntity verification) {
        entity.setVerification(verification);
        return this;
    }

    public UserJpaEntityGenerator createdAt(LocalDateTime createdAt) {
        entity.setCreatedAt(createdAt);
        return this;
    }

    public UserJpaEntityGenerator updatedAt(LocalDateTime updatedAt) {
        entity.setUpdatedAt(updatedAt);
        return this;
    }

    public UserJpaEntityGenerator players(List<PlayerJpaEntity> players) {
        entity.setPlayers(players);
        return this;
    }

    public UserJpaEntity build() {
        return entity;
    }
}
