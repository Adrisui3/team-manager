package com.manager.auth.adapter.out.persistence.mapper;

import com.manager.auth.adapter.out.persistence.users.UserVerificationJpaEntity;
import com.manager.auth.model.users.UserVerification;
import org.springframework.stereotype.Component;

@Component
public class UserVerificationMapper {

    public UserVerification toUserVerification(UserVerificationJpaEntity userVerificationJpaEntity) {
        if (userVerificationJpaEntity == null) {
            return null;
        }

        return UserVerification.builder()
                .id(userVerificationJpaEntity.getId())
                .expirationDate(userVerificationJpaEntity.getExpirationDate())
                .verificationCode(userVerificationJpaEntity.getVerificationCode())
                .userId(userVerificationJpaEntity.getUser() != null ? userVerificationJpaEntity.getUser().getId() : null)
                .version(userVerificationJpaEntity.getVersion())
                .build();
    }

    public UserVerificationJpaEntity toUserVerificationJpaEntity(UserVerification userVerification) {
        if (userVerification == null) {
            return null;
        }

        UserVerificationJpaEntity userVerificationJpaEntity = new UserVerificationJpaEntity();

        userVerificationJpaEntity.setVersion(userVerification.version());
        userVerificationJpaEntity.setId(userVerification.id());
        userVerificationJpaEntity.setExpirationDate(userVerification.expirationDate());
        userVerificationJpaEntity.setVerificationCode(userVerification.verificationCode());
        return userVerificationJpaEntity;
    }
}
