package com.manager.email.adapter.out.persistence;

import com.manager.email.generator.EmailGenerator;
import com.manager.email.generator.EmailOutboxJpaEntityGenerator;
import com.manager.email.model.Email;
import com.manager.email.model.EmailStatus;
import org.junit.jupiter.api.Test;

import java.time.LocalDateTime;
import java.util.UUID;

import static org.assertj.core.api.AssertionsForClassTypes.assertThat;

class EmailMapperTest {

    private static final UUID ID = UUID.fromString("11111111-1111-1111-1111-111111111111");
    private static final LocalDateTime DATE_TIME = LocalDateTime.of(2026, 1, 1, 10, 0);

    private final EmailMapper mapper = new EmailMapper();

    @Test
    void shouldMapJpaEntityToEmail() {
        //given
        EmailOutboxJpaEntity entity = EmailOutboxJpaEntityGenerator.emailOutboxJpaEntity()
                .id(ID)
                .createdAt(DATE_TIME)
                .sentAt(DATE_TIME.plusMinutes(5))
                .status(EmailStatus.SENT)
                .build();
        Email expected = EmailGenerator.email()
                .id(ID)
                .createdAt(DATE_TIME)
                .sentAt(DATE_TIME.plusMinutes(5))
                .status(EmailStatus.SENT)
                .build();

        //when
        Email email = mapper.toDomain(entity);

        //then
        assertThat(email).isEqualTo(expected);
    }

    @Test
    void shouldMapEmailToJpaEntity() {
        //given
        Email email = EmailGenerator.email()
                .id(ID)
                .createdAt(DATE_TIME)
                .sentAt(DATE_TIME.plusMinutes(5))
                .status(EmailStatus.SENT)
                .build();
        EmailOutboxJpaEntity expected = EmailOutboxJpaEntityGenerator.emailOutboxJpaEntity()
                .id(ID)
                .createdAt(DATE_TIME)
                .sentAt(DATE_TIME.plusMinutes(5))
                .status(EmailStatus.SENT)
                .build();

        //when
        EmailOutboxJpaEntity entity = mapper.toEntity(email);

        //then
        assertThat(entity)
                .usingRecursiveComparison()
                .isEqualTo(expected);
    }

    @Test
    void shouldReturnNullWhenJpaEntityIsNull() {
        //given - when - then
        assertThat(mapper.toDomain(null)).isNull();
    }

    @Test
    void shouldReturnNullWhenEmailIsNull() {
        //given - when - then
        assertThat(mapper.toEntity(null)).isNull();
    }
}
