package com.manager.payments.adapter.out.persistence.receipts;

import com.manager.payments.adapter.in.rest.dto.models.PaymentDto;
import com.manager.payments.adapter.in.rest.dto.models.PlayerDto;
import com.manager.payments.adapter.in.rest.dto.models.ReceiptDto;
import com.manager.payments.adapter.out.persistence.payments.PaymentMapper;
import com.manager.payments.adapter.out.persistence.players.PlayerMapper;
import com.manager.payments.generator.PaymentGenerator;
import com.manager.payments.generator.PaymentJpaEntityGenerator;
import com.manager.payments.generator.PlayerGenerator;
import com.manager.payments.generator.PlayerJpaEntityGenerator;
import com.manager.payments.generator.ReceiptGenerator;
import com.manager.payments.generator.ReceiptJpaEntityGenerator;
import com.manager.payments.model.payments.PaymentStatus;
import com.manager.payments.model.payments.Periodicity;
import com.manager.payments.model.players.Category;
import com.manager.payments.model.players.PlayerGender;
import com.manager.payments.model.players.PlayerStatus;
import com.manager.payments.model.receipts.Receipt;
import com.manager.payments.model.receipts.ReceiptStatus;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.UUID;

import static org.assertj.core.api.AssertionsForClassTypes.assertThat;

class ReceiptMapperTest {

    private static final UUID ID = UUID.fromString("11111111-1111-1111-1111-111111111111");
    private static final UUID PLAYER_ID = UUID.fromString("22222222-2222-2222-2222-222222222222");
    private static final UUID PAYMENT_ID = UUID.fromString("33333333-3333-3333-3333-333333333333");
    private static final LocalDateTime DATE_TIME = LocalDateTime.of(2026, 1, 1, 10, 0);
    private static final LocalDate DATE = LocalDate.of(2026, 1, 1);

    private final ReceiptMapper mapper = new ReceiptMapper(new PlayerMapper(), new PaymentMapper());

    @Test
    void shouldMapJpaEntityToReceipt() {
        //given
        ReceiptJpaEntity receiptJpaEntity = ReceiptJpaEntityGenerator.receiptJpaEntity()
                .id(ID)
                .issuedDate(DATE)
                .paymentDate(DATE.plusDays(5))
                .expiryDate(DATE.plusDays(15))
                .periodStartDate(DATE)
                .periodEndDate(DATE.plusMonths(1))
                .status(ReceiptStatus.PAID)
                .player(PlayerJpaEntityGenerator.playerJpaEntity().id(PLAYER_ID).createdAt(DATE_TIME).updatedAt(DATE_TIME).build())
                .payment(PaymentJpaEntityGenerator.paymentJpaEntity().id(PAYMENT_ID).createdAt(DATE_TIME).updatedAt(DATE_TIME).build())
                .createdAt(DATE_TIME)
                .updatedAt(DATE_TIME)
                .build();
        Receipt expected = ReceiptGenerator.receipt()
                .id(ID)
                .issuedDate(DATE)
                .paymentDate(DATE.plusDays(5))
                .expiryDate(DATE.plusDays(15))
                .periodStartDate(DATE)
                .periodEndDate(DATE.plusMonths(1))
                .status(ReceiptStatus.PAID)
                .player(PlayerGenerator.player().id(PLAYER_ID).createdAt(DATE_TIME).updatedAt(DATE_TIME).build())
                .payment(PaymentGenerator.payment().id(PAYMENT_ID).createdAt(DATE_TIME).updatedAt(DATE_TIME).build())
                .createdAt(DATE_TIME)
                .updatedAt(DATE_TIME)
                .build();

        //when
        Receipt receipt = mapper.toReceipt(receiptJpaEntity);

        //then
        assertThat(receipt).isEqualTo(expected);
    }

    @Test
    void shouldMapReceiptToJpaEntity() {
        //given
        Receipt receipt = ReceiptGenerator.receipt()
                .id(ID)
                .issuedDate(DATE)
                .paymentDate(DATE.plusDays(5))
                .expiryDate(DATE.plusDays(15))
                .periodStartDate(DATE)
                .periodEndDate(DATE.plusMonths(1))
                .status(ReceiptStatus.PAID)
                .player(PlayerGenerator.player().id(PLAYER_ID).createdAt(DATE_TIME).updatedAt(DATE_TIME).build())
                .payment(PaymentGenerator.payment().id(PAYMENT_ID).createdAt(DATE_TIME).updatedAt(DATE_TIME).build())
                .createdAt(DATE_TIME)
                .updatedAt(DATE_TIME)
                .build();
        ReceiptJpaEntity expected = ReceiptJpaEntityGenerator.receiptJpaEntity()
                .id(ID)
                .issuedDate(DATE)
                .paymentDate(DATE.plusDays(5))
                .expiryDate(DATE.plusDays(15))
                .periodStartDate(DATE)
                .periodEndDate(DATE.plusMonths(1))
                .status(ReceiptStatus.PAID)
                .player(PlayerJpaEntityGenerator.playerJpaEntity().id(PLAYER_ID).createdAt(DATE_TIME).updatedAt(DATE_TIME).build())
                .payment(PaymentJpaEntityGenerator.paymentJpaEntity().id(PAYMENT_ID).createdAt(DATE_TIME).updatedAt(DATE_TIME).build())
                .createdAt(DATE_TIME)
                .updatedAt(DATE_TIME)
                .build();

        //when
        ReceiptJpaEntity receiptJpaEntity = mapper.toReceiptJpaEntity(receipt);

        //then
        assertThat(receiptJpaEntity)
                .usingRecursiveComparison()
                .isEqualTo(expected);
    }

    @Test
    void shouldMapReceiptToDto() {
        //given
        Receipt receipt = ReceiptGenerator.receipt()
                .id(ID)
                .issuedDate(DATE)
                .paymentDate(DATE.plusDays(5))
                .expiryDate(DATE.plusDays(15))
                .status(ReceiptStatus.PAID)
                .player(PlayerGenerator.player().id(PLAYER_ID).build())
                .payment(PaymentGenerator.payment().id(PAYMENT_ID).build())
                .build();
        PlayerDto expectedPlayer = new PlayerDto(PLAYER_ID, "12345678", "John", "Doe", "player@test.com", null,
                LocalDate.of(2000, 1, 1), Category.SENIOR, PlayerStatus.ENABLED, PlayerGender.MASCULINO,
                "999999999", null, null);
        PaymentDto expectedPayment = new PaymentDto(PAYMENT_ID, "PAY-001", 50.0, "Monthly Fee",
                "Monthly membership fee", LocalDate.of(2025, 9, 1), LocalDate.of(2025, 9, 30), Periodicity.MONTHLY,
                PaymentStatus.ACTIVE);
        ReceiptDto expected = new ReceiptDto(ID, "REC-001", 50.0, DATE, DATE.plusDays(5), DATE.plusDays(15),
                ReceiptStatus.PAID, expectedPlayer, expectedPayment);

        //when
        ReceiptDto receiptDto = mapper.toReceiptDto(receipt);

        //then
        assertThat(receiptDto).isEqualTo(expected);
    }

    @Test
    void shouldMapAmountToZeroWhenReceiptAmountIsNull() {
        //given
        Receipt receipt = ReceiptGenerator.receipt()
                .amount(null)
                .build();

        //when
        ReceiptDto receiptDto = mapper.toReceiptDto(receipt);

        //then
        assertThat(receiptDto.amount()).isEqualTo(0.0);
    }

    @Test
    void shouldReturnNullWhenJpaEntityIsNull() {
        //given - when - then
        assertThat(mapper.toReceipt(null)).isNull();
    }

    @Test
    void shouldReturnNullWhenReceiptIsNullForJpaEntity() {
        //given - when - then
        assertThat(mapper.toReceiptJpaEntity(null)).isNull();
    }

    @Test
    void shouldReturnNullWhenReceiptIsNullForDto() {
        //given - when - then
        assertThat(mapper.toReceiptDto(null)).isNull();
    }
}
