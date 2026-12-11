package com.manager.payments.adapter.out.persistence.receipts;

import com.manager.payments.adapter.in.rest.dto.models.MovementDto;
import com.manager.payments.adapter.in.rest.dto.models.ReceiptDto;
import com.manager.payments.adapter.in.rest.dto.models.ReceiptMatchDto;
import com.manager.payments.adapter.out.persistence.payments.PaymentMapper;
import com.manager.payments.adapter.out.persistence.players.PlayerMapper;
import com.manager.payments.generator.MovementGenerator;
import com.manager.payments.generator.ReceiptGenerator;
import com.manager.payments.generator.ReceiptMatchGenerator;
import com.manager.payments.model.movements.ReceiptMatch;
import com.manager.payments.model.receipts.ReceiptStatus;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.util.UUID;

import static org.assertj.core.api.AssertionsForClassTypes.assertThat;

class ReceiptMatchMapperTest {

    private static final UUID ID = UUID.fromString("11111111-1111-1111-1111-111111111111");
    private static final LocalDate DATE = LocalDate.of(2026, 1, 1);

    private final ReceiptMatchMapper mapper =
            new ReceiptMatchMapper(new ReceiptMapper(new PlayerMapper(), new PaymentMapper()));

    @Test
    void shouldMapReceiptMatchToDto() {
        //given
        ReceiptMatch receiptMatch = ReceiptMatchGenerator.receiptMatch()
                .receipt(ReceiptGenerator.receipt()
                        .id(ID)
                        .issuedDate(DATE)
                        .expiryDate(DATE.plusDays(15))
                        .build())
                .movement(MovementGenerator.movement().build())
                .amountCorrect(true)
                .build();
        ReceiptMatchDto expected = new ReceiptMatchDto(
                new ReceiptDto(ID, "REC-001", 50.0, DATE, null, DATE.plusDays(15), ReceiptStatus.PENDING, null, null),
                new MovementDto(LocalDate.of(2026, 3, 1), LocalDate.of(2026, 3, 5), "Transferencia",
                        "12345678-PAY-001-092025", BigDecimal.valueOf(50).setScale(2, RoundingMode.HALF_UP)),
                true);

        //when
        ReceiptMatchDto receiptMatchDto = mapper.toReceiptMatchDto(receiptMatch);

        //then
        assertThat(receiptMatchDto).isEqualTo(expected);
    }

    @Test
    void shouldMapNullReceiptAndMovementToNull() {
        //given
        ReceiptMatch receiptMatch = ReceiptMatchGenerator.receiptMatch()
                .receipt(null)
                .movement(null)
                .amountCorrect(false)
                .build();
        ReceiptMatchDto expected = new ReceiptMatchDto(null, null, false);

        //when
        ReceiptMatchDto receiptMatchDto = mapper.toReceiptMatchDto(receiptMatch);

        //then
        assertThat(receiptMatchDto).isEqualTo(expected);
    }

    @Test
    void shouldReturnNullWhenReceiptMatchIsNull() {
        //given - when - then
        assertThat(mapper.toReceiptMatchDto(null)).isNull();
    }
}
