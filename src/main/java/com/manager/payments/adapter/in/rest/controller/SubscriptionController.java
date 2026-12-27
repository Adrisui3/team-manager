package com.manager.payments.adapter.in.rest.controller;

import com.manager.payments.adapter.in.rest.dto.models.SubscriptionDto;
import com.manager.payments.adapter.in.rest.dto.request.CreateSubscriptionRequestDTO;
import com.manager.payments.adapter.out.persistence.subscriptions.SubscriptionMapper;
import com.manager.payments.application.port.in.subscriptions.CancelSubscriptionUseCase;
import com.manager.payments.application.port.in.subscriptions.FindSubscriptionUseCase;
import com.manager.payments.application.port.in.subscriptions.SubscribePlayerToPaymentUseCase;
import com.manager.payments.model.subscriptions.Subscription;
import com.manager.shared.response.ErrorResponse;
import com.manager.shared.response.ResponseDto;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.net.URI;
import java.util.UUID;

@Tag(name = "Subscriptions", description = "Subscriptions management endpoints")
@RestController
@RequestMapping("/v1/subscriptions")
@RequiredArgsConstructor
@PreAuthorize("hasAnyRole('ADMIN', 'COACH')")
public class SubscriptionController {

    private final SubscribePlayerToPaymentUseCase subscribePlayerToPaymentUseCase;
    private final FindSubscriptionUseCase findSubscriptionUseCase;
    private final CancelSubscriptionUseCase cancelSubscriptionUseCase;
    private final SubscriptionMapper subscriptionMapper;

    @Operation(summary = "Get subscription by id")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Subscription found", useReturnTypeSchema = true),
            @ApiResponse(responseCode = "400", description = "Invalid subscription id",
                    content = @Content(mediaType = "application/json", schema = @Schema(implementation =
                            ErrorResponse.class))),
            @ApiResponse(responseCode = "404", description = "Subscription not found",
                    content = @Content(mediaType = "application/json", schema = @Schema(implementation =
                            ErrorResponse.class)))
    })
    @GetMapping("/{subscriptionId}")
    public ResponseEntity<ResponseDto<SubscriptionDto>> getSubscription(@PathVariable("subscriptionId") UUID subscriptionId) {
        Subscription subscription = findSubscriptionUseCase.findById(subscriptionId);
        return ResponseEntity.ok(new ResponseDto<>(subscriptionMapper.toSubscriptionDto(subscription)));
    }

    @Operation(summary = "Subscribes a player to a payment")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "201", description = "Subscription created",
                    useReturnTypeSchema = true),
            @ApiResponse(responseCode = "400", description = "Missing player or payment id, or invalid end date",
                    content = @Content(mediaType = "application/json", schema = @Schema(implementation =
                            ErrorResponse.class))),
            @ApiResponse(responseCode = "404", description = "Player or payment not found",
                    content = @Content(mediaType = "application/json", schema = @Schema(implementation =
                            ErrorResponse.class))),
            @ApiResponse(responseCode = "409", description = "Subscription already exists",
                    content = @Content(mediaType = "application/json", schema = @Schema(implementation =
                            ErrorResponse.class)))
    })
    @PostMapping
    public ResponseEntity<ResponseDto<SubscriptionDto>> createSubscription(@Valid @RequestBody CreateSubscriptionRequestDTO requestDTO) {
        Subscription subscription = subscribePlayerToPaymentUseCase.subscribe(requestDTO.playerId(),
                requestDTO.paymentId(), requestDTO.endDate());
        return ResponseEntity.created(URI.create("/v1/subscriptions/" + subscription.id()))
                .body(new ResponseDto<>(subscriptionMapper.toSubscriptionDto(subscription)));
    }

    @Operation(summary = "Cancel subscription", description = "Only active subscriptions can be cancelled")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Subscription cancelled", useReturnTypeSchema = true),
            @ApiResponse(responseCode = "400", description = "Invalid subscription id",
                    content = @Content(mediaType = "application/json", schema = @Schema(implementation =
                            ErrorResponse.class))),
            @ApiResponse(responseCode = "404", description = "Subscription not found",
                    content = @Content(mediaType = "application/json", schema = @Schema(implementation =
                            ErrorResponse.class))),
            @ApiResponse(responseCode = "409", description = "Subscription is not active",
                    content = @Content(mediaType = "application/json", schema = @Schema(implementation =
                            ErrorResponse.class)))
    })
    @DeleteMapping("/{subscriptionId}")
    public ResponseEntity<ResponseDto<SubscriptionDto>> cancelSubscription(@PathVariable("subscriptionId") UUID subscriptionId) {
        Subscription subscription = cancelSubscriptionUseCase.cancel(subscriptionId);
        return ResponseEntity.ok(new ResponseDto<>(subscriptionMapper.toSubscriptionDto(subscription)));
    }
}
