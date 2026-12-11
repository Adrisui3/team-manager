package com.manager.payments.generator;

import com.manager.payments.adapter.out.persistence.players.PlayerJpaEntity;
import com.manager.payments.model.players.Category;
import com.manager.payments.model.players.PlayerGender;
import com.manager.payments.model.players.PlayerStatus;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.UUID;

public final class PlayerJpaEntityGenerator {

    private final PlayerJpaEntity entity;

    private PlayerJpaEntityGenerator() {
        this.entity = new PlayerJpaEntity();
    }

    public static PlayerJpaEntityGenerator playerJpaEntity() {
        PlayerJpaEntityGenerator generator = new PlayerJpaEntityGenerator();
        generator.id(UUID.randomUUID());
        generator.personalId("12345678");
        generator.name("John");
        generator.surname("Doe");
        generator.email("player@test.com");
        generator.birthDate(LocalDate.of(2000, 1, 1));
        generator.category(Category.SENIOR);
        generator.status(PlayerStatus.ENABLED);
        generator.gender(PlayerGender.MASCULINO);
        generator.phoneNumber("999999999");
        generator.createdAt(LocalDateTime.now());
        generator.updatedAt(LocalDateTime.now());
        return generator;
    }

    public PlayerJpaEntityGenerator id(UUID id) {
        entity.setId(id);
        return this;
    }

    public PlayerJpaEntityGenerator personalId(String personalId) {
        entity.setPersonalId(personalId);
        return this;
    }

    public PlayerJpaEntityGenerator name(String name) {
        entity.setName(name);
        return this;
    }

    public PlayerJpaEntityGenerator surname(String surname) {
        entity.setSurname(surname);
        return this;
    }

    public PlayerJpaEntityGenerator email(String email) {
        entity.setEmail(email);
        return this;
    }

    public PlayerJpaEntityGenerator secondaryEmail(String secondaryEmail) {
        entity.setSecondaryEmail(secondaryEmail);
        return this;
    }

    public PlayerJpaEntityGenerator birthDate(LocalDate birthDate) {
        entity.setBirthDate(birthDate);
        return this;
    }

    public PlayerJpaEntityGenerator category(Category category) {
        entity.setCategory(category);
        return this;
    }

    public PlayerJpaEntityGenerator status(PlayerStatus status) {
        entity.setStatus(status);
        return this;
    }

    public PlayerJpaEntityGenerator gender(PlayerGender gender) {
        entity.setGender(gender);
        return this;
    }

    public PlayerJpaEntityGenerator phoneNumber(String phoneNumber) {
        entity.setPhoneNumber(phoneNumber);
        return this;
    }

    public PlayerJpaEntityGenerator secondaryPhoneNumber(String secondaryPhoneNumber) {
        entity.setSecondaryPhoneNumber(secondaryPhoneNumber);
        return this;
    }

    public PlayerJpaEntityGenerator updatedAt(LocalDateTime updatedAt) {
        entity.setUpdatedAt(updatedAt);
        return this;
    }

    public PlayerJpaEntityGenerator createdAt(LocalDateTime createdAt) {
        entity.setCreatedAt(createdAt);
        return this;
    }

    public PlayerJpaEntityGenerator userId(UUID userId) {
        entity.setUserId(userId);
        return this;
    }

    public PlayerJpaEntity build() {
        return entity;
    }
}
