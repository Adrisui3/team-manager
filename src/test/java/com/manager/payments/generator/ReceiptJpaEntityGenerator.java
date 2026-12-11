package com.manager.payments.generator;

import com.manager.payments.adapter.out.persistence.payments.PaymentJpaEntity;
import com.manager.payments.adapter.out.persistence.players.PlayerJpaEntity;
import com.manager.payments.adapter.out.persistence.receipts.ReceiptJpaEntity;
import com.manager.payments.model.receipts.ReceiptStatus;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.UUID;

public final class ReceiptJpaEntityGenerator {

    private final ReceiptJpaEntity entity;

    private ReceiptJpaEntityGenerator() {
        this.entity = new ReceiptJpaEntity();
    }

    public static ReceiptJpaEntityGenerator receiptJpaEntity() {
        ReceiptJpaEntityGenerator generator = new ReceiptJpaEntityGenerator();
        generator.code("REC-001");
        generator.amount(BigDecimal.valueOf(50).setScale(2, RoundingMode.HALF_UP));
        generator.issuedDate(LocalDate.now());
        generator.expiryDate(LocalDate.now().plusDays(15));
        generator.status(ReceiptStatus.PENDING);
        return generator;
    }

    public ReceiptJpaEntityGenerator id(UUID id) {
        entity.setId(id);
        return this;
    }

    public ReceiptJpaEntityGenerator code(String code) {
        entity.setCode(code);
        return this;
    }

    public ReceiptJpaEntityGenerator amount(BigDecimal amount) {
        entity.setAmount(amount);
        return this;
    }

    public ReceiptJpaEntityGenerator issuedDate(LocalDate issuedDate) {
        entity.setIssuedDate(issuedDate);
        return this;
    }

    public ReceiptJpaEntityGenerator paymentDate(LocalDate paymentDate) {
        entity.setPaymentDate(paymentDate);
        return this;
    }

    public ReceiptJpaEntityGenerator expiryDate(LocalDate expiryDate) {
        entity.setExpiryDate(expiryDate);
        return this;
    }

    public ReceiptJpaEntityGenerator periodStartDate(LocalDate periodStartDate) {
        entity.setPeriodStartDate(periodStartDate);
        return this;
    }

    public ReceiptJpaEntityGenerator periodEndDate(LocalDate periodEndDate) {
        entity.setPeriodEndDate(periodEndDate);
        return this;
    }

    public ReceiptJpaEntityGenerator status(ReceiptStatus status) {
        entity.setStatus(status);
        return this;
    }

    public ReceiptJpaEntityGenerator player(PlayerJpaEntity player) {
        entity.setPlayer(player);
        return this;
    }

    public ReceiptJpaEntityGenerator payment(PaymentJpaEntity payment) {
        entity.setPayment(payment);
        return this;
    }

    public ReceiptJpaEntityGenerator updatedAt(LocalDateTime updatedAt) {
        entity.setUpdatedAt(updatedAt);
        return this;
    }

    public ReceiptJpaEntityGenerator createdAt(LocalDateTime createdAt) {
        entity.setCreatedAt(createdAt);
        return this;
    }

    public ReceiptJpaEntity build() {
        return entity;
    }
}
