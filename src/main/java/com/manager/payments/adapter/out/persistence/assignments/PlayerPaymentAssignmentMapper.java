package com.manager.payments.adapter.out.persistence.assignments;

import com.manager.payments.adapter.in.rest.dto.models.PlayerPaymentAssignmentDto;
import com.manager.payments.adapter.out.persistence.payments.PaymentMapper;
import com.manager.payments.adapter.out.persistence.players.PlayerMapper;
import com.manager.payments.model.assignments.PlayerPaymentAssignment;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class PlayerPaymentAssignmentMapper {

    private final PlayerMapper playerMapper;
    private final PaymentMapper paymentMapper;

    public PlayerPaymentAssignment toPlayerPaymentAssignment(PlayerPaymentAssignmentJpaEntity entity) {
        if (entity == null) {
            return null;
        }

        return PlayerPaymentAssignment.builder()
                .id(entity.getId())
                .player(playerMapper.toPlayer(entity.getPlayer()))
                .payment(paymentMapper.toPayment(entity.getPayment()))
                .build();
    }

    public PlayerPaymentAssignmentJpaEntity toPlayerPaymentAssignmentJpaEntity(PlayerPaymentAssignment playerPaymentAssignment) {
        if (playerPaymentAssignment == null) {
            return null;
        }

        PlayerPaymentAssignmentJpaEntity entity = new PlayerPaymentAssignmentJpaEntity();
        entity.setId(playerPaymentAssignment.id());
        entity.setPlayer(playerMapper.toPlayerJpaEntity(playerPaymentAssignment.player()));
        entity.setPayment(paymentMapper.toPaymentJpaEntity(playerPaymentAssignment.payment()));
        return entity;
    }

    public PlayerPaymentAssignmentDto toPlayerPaymentAssignmentDto(PlayerPaymentAssignment playerPaymentAssignment) {
        if (playerPaymentAssignment == null) {
            return null;
        }

        return new PlayerPaymentAssignmentDto(
                playerPaymentAssignment.id(),
                playerMapper.toPlayerDto(playerPaymentAssignment.player()),
                paymentMapper.toPaymentDto(playerPaymentAssignment.payment())
        );
    }
}
