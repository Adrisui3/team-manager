package com.manager.payments.adapter.in.rest.dto.request;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotNull;

import java.time.LocalDate;
import java.util.UUID;

@Schema(name = "CreateSubscriptionRequest", description = "Payload to subscribe a player to a payment")
public record CreateSubscriptionRequestDTO(
        @NotNull @Schema(description = "Player id") UUID playerId,
        @NotNull @Schema(description = "Payment id") UUID paymentId,
        @Schema(description = "Subscription end date. Open-ended if omitted. Cannot be in the past nor after the " +
                "payment end date", example = "2027-03-31") LocalDate endDate) {
}
