package com.manager.payments.adapter.out.persistence.receipts;

import com.manager.payments.adapter.in.rest.dto.models.ReceiptDto;
import com.manager.payments.adapter.out.persistence.payments.PaymentMapper;
import com.manager.payments.adapter.out.persistence.players.PlayerMapper;
import com.manager.payments.model.receipts.Receipt;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class ReceiptMapper {

    private final PlayerMapper playerMapper;
    private final PaymentMapper paymentMapper;

    public Receipt toReceipt(ReceiptJpaEntity receiptJpaEntity) {
        if (receiptJpaEntity == null) {
            return null;
        }

        return Receipt.builder()
                .id(receiptJpaEntity.getId())
                .code(receiptJpaEntity.getCode())
                .amount(receiptJpaEntity.getAmount())
                .issuedDate(receiptJpaEntity.getIssuedDate())
                .paymentDate(receiptJpaEntity.getPaymentDate())
                .expiryDate(receiptJpaEntity.getExpiryDate())
                .periodStartDate(receiptJpaEntity.getPeriodStartDate())
                .periodEndDate(receiptJpaEntity.getPeriodEndDate())
                .status(receiptJpaEntity.getStatus())
                .player(playerMapper.toPlayer(receiptJpaEntity.getPlayer()))
                .payment(paymentMapper.toPayment(receiptJpaEntity.getPayment()))
                .updatedAt(receiptJpaEntity.getUpdatedAt())
                .createdAt(receiptJpaEntity.getCreatedAt())
                .version(receiptJpaEntity.getVersion())
                .build();
    }

    public ReceiptJpaEntity toReceiptJpaEntity(Receipt receipt) {
        if (receipt == null) {
            return null;
        }

        ReceiptJpaEntity receiptJpaEntity = new ReceiptJpaEntity();

        receiptJpaEntity.setVersion(receipt.version());
        receiptJpaEntity.setId(receipt.id());
        receiptJpaEntity.setCode(receipt.code());
        receiptJpaEntity.setAmount(receipt.amount());
        receiptJpaEntity.setIssuedDate(receipt.issuedDate());
        receiptJpaEntity.setPaymentDate(receipt.paymentDate());
        receiptJpaEntity.setExpiryDate(receipt.expiryDate());
        receiptJpaEntity.setPeriodStartDate(receipt.periodStartDate());
        receiptJpaEntity.setPeriodEndDate(receipt.periodEndDate());
        receiptJpaEntity.setStatus(receipt.status());
        receiptJpaEntity.setCreatedAt(receipt.createdAt());
        receiptJpaEntity.setUpdatedAt(receipt.updatedAt());
        receiptJpaEntity.setPlayer(playerMapper.toPlayerJpaEntity(receipt.player()));
        receiptJpaEntity.setPayment(paymentMapper.toPaymentJpaEntity(receipt.payment()));
        return receiptJpaEntity;
    }

    public ReceiptDto toReceiptDto(Receipt receipt) {
        if (receipt == null) {
            return null;
        }

        return new ReceiptDto(
                receipt.id(),
                receipt.code(),
                receipt.amount() != null ? receipt.amount().doubleValue() : 0.0d,
                receipt.issuedDate(),
                receipt.paymentDate(),
                receipt.expiryDate(),
                receipt.status(),
                playerMapper.toPlayerDto(receipt.player()),
                paymentMapper.toPaymentDto(receipt.payment())
        );
    }
}
