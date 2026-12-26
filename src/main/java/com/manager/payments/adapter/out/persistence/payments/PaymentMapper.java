package com.manager.payments.adapter.out.persistence.payments;

import com.manager.payments.adapter.in.rest.dto.models.PaymentDto;
import com.manager.payments.model.payments.Payment;
import org.springframework.stereotype.Component;

@Component
public class PaymentMapper {

    public Payment toPayment(PaymentJpaEntity paymentJpaEntity) {
        if (paymentJpaEntity == null) {
            return null;
        }

        return Payment.builder()
                .id(paymentJpaEntity.getId())
                .code(paymentJpaEntity.getCode())
                .amount(paymentJpaEntity.getAmount())
                .name(paymentJpaEntity.getName())
                .description(paymentJpaEntity.getDescription())
                .startDate(paymentJpaEntity.getStartDate())
                .endDate(paymentJpaEntity.getEndDate())
                .periodicity(paymentJpaEntity.getPeriodicity())
                .status(paymentJpaEntity.getStatus())
                .updatedAt(paymentJpaEntity.getUpdatedAt())
                .createdAt(paymentJpaEntity.getCreatedAt())
                .version(paymentJpaEntity.getVersion())
                .build();
    }

    public PaymentDto toPaymentDto(Payment payment) {
        if (payment == null) {
            return null;
        }

        return new PaymentDto(
                payment.id(),
                payment.code(),
                payment.amount() != null ? payment.amount().doubleValue() : 0.0d,
                payment.name(),
                payment.description(),
                payment.startDate(),
                payment.endDate(),
                payment.periodicity(),
                payment.status()
        );
    }

    public PaymentJpaEntity toPaymentJpaEntity(Payment payment) {
        if (payment == null) {
            return null;
        }

        PaymentJpaEntity paymentJpaEntity = new PaymentJpaEntity();

        paymentJpaEntity.setVersion(payment.version());
        paymentJpaEntity.setId(payment.id());
        paymentJpaEntity.setCode(payment.code());
        paymentJpaEntity.setAmount(payment.amount());
        paymentJpaEntity.setName(payment.name());
        paymentJpaEntity.setDescription(payment.description());
        paymentJpaEntity.setStartDate(payment.startDate());
        paymentJpaEntity.setEndDate(payment.endDate());
        paymentJpaEntity.setCreatedAt(payment.createdAt());
        paymentJpaEntity.setUpdatedAt(payment.updatedAt());
        paymentJpaEntity.setPeriodicity(payment.periodicity());
        paymentJpaEntity.setStatus(payment.status());
        return paymentJpaEntity;
    }
}
