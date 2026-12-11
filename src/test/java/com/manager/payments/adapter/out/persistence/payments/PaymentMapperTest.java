package com.manager.payments.adapter.out.persistence.payments;

import com.manager.payments.adapter.in.rest.dto.models.PaymentDto;
import com.manager.payments.generator.PaymentGenerator;
import com.manager.payments.generator.PaymentJpaEntityGenerator;
import com.manager.payments.model.payments.Payment;
import com.manager.payments.model.payments.PaymentStatus;
import com.manager.payments.model.payments.Periodicity;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.UUID;

import static org.assertj.core.api.AssertionsForClassTypes.assertThat;

class PaymentMapperTest {

    private static final UUID ID = UUID.fromString("11111111-1111-1111-1111-111111111111");
    private static final LocalDateTime DATE_TIME = LocalDateTime.of(2026, 1, 1, 10, 0);

    private final PaymentMapper mapper = new PaymentMapper();

    @Test
    void shouldMapJpaEntityToPayment() {
        //given
        PaymentJpaEntity paymentJpaEntity = PaymentJpaEntityGenerator.paymentJpaEntity()
                .id(ID)
                .createdAt(DATE_TIME)
                .updatedAt(DATE_TIME)
                .build();
        Payment expected = PaymentGenerator.payment()
                .id(ID)
                .createdAt(DATE_TIME)
                .updatedAt(DATE_TIME)
                .build();

        //when
        Payment payment = mapper.toPayment(paymentJpaEntity);

        //then
        assertThat(payment).isEqualTo(expected);
    }

    @Test
    void shouldMapPaymentToJpaEntity() {
        //given
        Payment payment = PaymentGenerator.payment()
                .id(ID)
                .createdAt(DATE_TIME)
                .updatedAt(DATE_TIME)
                .build();
        PaymentJpaEntity expected = PaymentJpaEntityGenerator.paymentJpaEntity()
                .id(ID)
                .createdAt(DATE_TIME)
                .updatedAt(DATE_TIME)
                .build();

        //when
        PaymentJpaEntity paymentJpaEntity = mapper.toPaymentJpaEntity(payment);

        //then
        assertThat(paymentJpaEntity)
                .usingRecursiveComparison()
                .isEqualTo(expected);
    }

    @Test
    void shouldMapPaymentToDto() {
        //given
        Payment payment = PaymentGenerator.payment()
                .id(ID)
                .build();
        PaymentDto expected = new PaymentDto(ID, "PAY-001", 50.0, "Monthly Fee", "Monthly membership fee",
                LocalDate.of(2025, 9, 1), LocalDate.of(2025, 9, 30), Periodicity.MONTHLY, PaymentStatus.ACTIVE);

        //when
        PaymentDto paymentDto = mapper.toPaymentDto(payment);

        //then
        assertThat(paymentDto).isEqualTo(expected);
    }

    @Test
    void shouldMapAmountToZeroWhenPaymentAmountIsNull() {
        //given
        Payment payment = PaymentGenerator.payment()
                .amount(null)
                .build();

        //when
        PaymentDto paymentDto = mapper.toPaymentDto(payment);

        //then
        assertThat(paymentDto.amount()).isEqualTo(0.0);
    }

    @Test
    void shouldReturnNullWhenJpaEntityIsNull() {
        //given - when - then
        assertThat(mapper.toPayment(null)).isNull();
    }

    @Test
    void shouldReturnNullWhenPaymentIsNullForJpaEntity() {
        //given - when - then
        assertThat(mapper.toPaymentJpaEntity(null)).isNull();
    }

    @Test
    void shouldReturnNullWhenPaymentIsNullForDto() {
        //given - when - then
        assertThat(mapper.toPaymentDto(null)).isNull();
    }
}
