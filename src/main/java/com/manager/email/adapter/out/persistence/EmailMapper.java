package com.manager.email.adapter.out.persistence;

import com.manager.email.model.Email;
import org.springframework.stereotype.Component;

@Component
public class EmailMapper {

    public Email toDomain(EmailOutboxJpaEntity entity) {
        if (entity == null) {
            return null;
        }

        return Email.builder()
                .id(entity.getId())
                .toEmail(entity.getToEmail())
                .subject(entity.getSubject())
                .body(entity.getBody())
                .createdAt(entity.getCreatedAt())
                .sentAt(entity.getSentAt())
                .status(entity.getStatus())
                .version(entity.getVersion())
                .build();
    }

    public EmailOutboxJpaEntity toEntity(Email email) {
        if (email == null) {
            return null;
        }

        EmailOutboxJpaEntity entity = new EmailOutboxJpaEntity();

        entity.setVersion(email.version());
        entity.setId(email.id());
        entity.setToEmail(email.toEmail());
        entity.setSubject(email.subject());
        entity.setBody(email.body());
        entity.setCreatedAt(email.createdAt());
        entity.setSentAt(email.sentAt());
        entity.setStatus(email.status());
        return entity;
    }
}
