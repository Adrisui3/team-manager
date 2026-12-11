package com.manager.payments.adapter.out.persistence.receipts;

import com.manager.payments.adapter.in.rest.dto.models.MovementDto;
import com.manager.payments.adapter.in.rest.dto.models.ReceiptMatchDto;
import com.manager.payments.model.movements.Movement;
import com.manager.payments.model.movements.ReceiptMatch;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class ReceiptMatchMapper {

    private final ReceiptMapper receiptMapper;

    public ReceiptMatchDto toReceiptMatchDto(ReceiptMatch receiptMatch) {
        if (receiptMatch == null) {
            return null;
        }

        return new ReceiptMatchDto(
                receiptMapper.toReceiptDto(receiptMatch.receipt()),
                toMovementDto(receiptMatch.movement()),
                receiptMatch.amountCorrect()
        );
    }

    private MovementDto toMovementDto(Movement movement) {
        if (movement == null) {
            return null;
        }

        return new MovementDto(
                movement.date(),
                movement.valueDate(),
                movement.movementName(),
                movement.concept(),
                movement.amount()
        );
    }
}
