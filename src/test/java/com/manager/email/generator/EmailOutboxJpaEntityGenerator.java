package com.manager.email.generator;

import com.manager.email.adapter.out.persistence.EmailOutboxJpaEntity;
import com.manager.email.model.EmailStatus;

import java.time.LocalDateTime;
import java.util.UUID;

public final class EmailOutboxJpaEntityGenerator {

    private final EmailOutboxJpaEntity entity;

    private EmailOutboxJpaEntityGenerator() {
        this.entity = new EmailOutboxJpaEntity();
    }

    public static EmailOutboxJpaEntityGenerator emailOutboxJpaEntity() {
        EmailOutboxJpaEntityGenerator generator = new EmailOutboxJpaEntityGenerator();
        generator.toEmail("test@test.com");
        generator.subject("subject");
        generator.body("body");
        generator.createdAt(LocalDateTime.now());
        generator.status(EmailStatus.PENDING);
        return generator;
    }

    public EmailOutboxJpaEntityGenerator id(UUID id) {
        entity.setId(id);
        return this;
    }

    public EmailOutboxJpaEntityGenerator toEmail(String toEmail) {
        entity.setToEmail(toEmail);
        return this;
    }

    public EmailOutboxJpaEntityGenerator subject(String subject) {
        entity.setSubject(subject);
        return this;
    }

    public EmailOutboxJpaEntityGenerator body(String body) {
        entity.setBody(body);
        return this;
    }

    public EmailOutboxJpaEntityGenerator createdAt(LocalDateTime createdAt) {
        entity.setCreatedAt(createdAt);
        return this;
    }

    public EmailOutboxJpaEntityGenerator sentAt(LocalDateTime sentAt) {
        entity.setSentAt(sentAt);
        return this;
    }

    public EmailOutboxJpaEntityGenerator status(EmailStatus status) {
        entity.setStatus(status);
        return this;
    }

    public EmailOutboxJpaEntity build() {
        return entity;
    }
}
