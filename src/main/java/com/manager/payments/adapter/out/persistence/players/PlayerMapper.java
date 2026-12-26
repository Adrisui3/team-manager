package com.manager.payments.adapter.out.persistence.players;

import com.manager.payments.adapter.in.rest.dto.models.PlayerDto;
import com.manager.payments.model.players.Player;
import org.springframework.stereotype.Component;

@Component
public class PlayerMapper {

    public Player toPlayer(PlayerJpaEntity playerJpaEntity) {
        if (playerJpaEntity == null) {
            return null;
        }

        return Player.builder()
                .id(playerJpaEntity.getId())
                .personalId(playerJpaEntity.getPersonalId())
                .name(playerJpaEntity.getName())
                .surname(playerJpaEntity.getSurname())
                .email(playerJpaEntity.getEmail())
                .secondaryEmail(playerJpaEntity.getSecondaryEmail())
                .birthDate(playerJpaEntity.getBirthDate())
                .category(playerJpaEntity.getCategory())
                .status(playerJpaEntity.getStatus())
                .gender(playerJpaEntity.getGender())
                .phoneNumber(playerJpaEntity.getPhoneNumber())
                .secondaryPhoneNumber(playerJpaEntity.getSecondaryPhoneNumber())
                .updatedAt(playerJpaEntity.getUpdatedAt())
                .createdAt(playerJpaEntity.getCreatedAt())
                .userId(playerJpaEntity.getUserId())
                .version(playerJpaEntity.getVersion())
                .build();
    }

    public PlayerJpaEntity toPlayerJpaEntity(Player player) {
        if (player == null) {
            return null;
        }

        PlayerJpaEntity playerJpaEntity = new PlayerJpaEntity();

        playerJpaEntity.setVersion(player.version());
        playerJpaEntity.setId(player.id());
        playerJpaEntity.setPersonalId(player.personalId());
        playerJpaEntity.setName(player.name());
        playerJpaEntity.setSurname(player.surname());
        playerJpaEntity.setEmail(player.email());
        playerJpaEntity.setSecondaryEmail(player.secondaryEmail());
        playerJpaEntity.setBirthDate(player.birthDate());
        playerJpaEntity.setPhoneNumber(player.phoneNumber());
        playerJpaEntity.setSecondaryPhoneNumber(player.secondaryPhoneNumber());
        playerJpaEntity.setCategory(player.category());
        playerJpaEntity.setCreatedAt(player.createdAt());
        playerJpaEntity.setUpdatedAt(player.updatedAt());
        playerJpaEntity.setGender(player.gender());
        playerJpaEntity.setStatus(player.status());
        playerJpaEntity.setUserId(player.userId());
        return playerJpaEntity;
    }

    public PlayerDto toPlayerDto(Player player) {
        if (player == null) {
            return null;
        }

        return new PlayerDto(
                player.id(),
                player.personalId(),
                player.name(),
                player.surname(),
                player.email(),
                player.secondaryEmail(),
                player.birthDate(),
                player.category(),
                player.status(),
                player.gender(),
                player.phoneNumber(),
                player.secondaryPhoneNumber(),
                player.userId()
        );
    }
}
