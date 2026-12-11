package com.manager.payments.adapter.in.rest.dto.request;

import com.manager.payments.model.payments.Periodicity;
import jakarta.validation.ConstraintViolation;
import jakarta.validation.Validation;
import jakarta.validation.Validator;
import jakarta.validation.ValidatorFactory;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;
import java.util.Set;

import static org.assertj.core.api.Assertions.assertThat;

class CreatePaymentRequestDTOTest {

    private static ValidatorFactory factory;
    private static Validator validator;

    @BeforeAll
    static void setUp() {
        factory = Validation.buildDefaultValidatorFactory();
        validator = factory.getValidator();
    }

    @AfterAll
    static void tearDown() {
        factory.close();
    }

    @Test
    void nullAmountIsReportedAsFieldViolation() {
        CreatePaymentRequestDTO dto = request(null);

        Set<ConstraintViolation<CreatePaymentRequestDTO>> violations = validator.validate(dto);

        assertThat(violations).hasSize(1);
        assertThat(violations.iterator().next().getPropertyPath().toString()).isEqualTo("amount");
    }

    @Test
    void validRequestHasNoViolations() {
        assertThat(validator.validate(request(25.0))).isEmpty();
    }

    private static CreatePaymentRequestDTO request(Double amount) {
        return new CreatePaymentRequestDTO(amount, "CODE1", "Monthly fee", "desc",
                LocalDate.of(2026, 1, 1), LocalDate.of(2026, 12, 31), Periodicity.values()[0]);
    }
}
