package com.manager.payments.generator;

import com.manager.payments.adapter.out.persistence.payments.PaymentJpaEntity;
import com.manager.payments.model.payments.PaymentStatus;
import com.manager.payments.model.payments.Periodicity;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.UUID;

public final class PaymentJpaEntityGenerator {

    private final PaymentJpaEntity entity;

    private PaymentJpaEntityGenerator() {
        this.entity = new PaymentJpaEntity();
    }

    public static PaymentJpaEntityGenerator paymentJpaEntity() {
        PaymentJpaEntityGenerator generator = new PaymentJpaEntityGenerator();
        generator.id(UUID.randomUUID());
        generator.code("PAY-001");
        generator.amount(BigDecimal.valueOf(50));
        generator.name("Monthly Fee");
        generator.description("Monthly membership fee");
        generator.startDate(LocalDate.of(2025, 9, 1));
        generator.endDate(LocalDate.of(2025, 9, 30));
        generator.periodicity(Periodicity.MONTHLY);
        generator.status(PaymentStatus.ACTIVE);
        generator.createdAt(LocalDateTime.now());
        generator.updatedAt(LocalDateTime.now());
        return generator;
    }

    public PaymentJpaEntityGenerator id(UUID id) {
        entity.setId(id);
        return this;
    }

    public PaymentJpaEntityGenerator code(String code) {
        entity.setCode(code);
        return this;
    }

    public PaymentJpaEntityGenerator amount(BigDecimal amount) {
        entity.setAmount(amount);
        return this;
    }

    public PaymentJpaEntityGenerator name(String name) {
        entity.setName(name);
        return this;
    }

    public PaymentJpaEntityGenerator description(String description) {
        entity.setDescription(description);
        return this;
    }

    public PaymentJpaEntityGenerator startDate(LocalDate startDate) {
        entity.setStartDate(startDate);
        return this;
    }

    public PaymentJpaEntityGenerator endDate(LocalDate endDate) {
        entity.setEndDate(endDate);
        return this;
    }

    public PaymentJpaEntityGenerator periodicity(Periodicity periodicity) {
        entity.setPeriodicity(periodicity);
        return this;
    }

    public PaymentJpaEntityGenerator status(PaymentStatus status) {
        entity.setStatus(status);
        return this;
    }

    public PaymentJpaEntityGenerator updatedAt(LocalDateTime updatedAt) {
        entity.setUpdatedAt(updatedAt);
        return this;
    }

    public PaymentJpaEntityGenerator createdAt(LocalDateTime createdAt) {
        entity.setCreatedAt(createdAt);
        return this;
    }

    public PaymentJpaEntity build() {
        return entity;
    }
}
