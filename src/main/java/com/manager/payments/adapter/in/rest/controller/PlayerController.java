package com.manager.payments.adapter.in.rest.controller;

import com.manager.payments.adapter.in.rest.dto.models.PlayerDto;
import com.manager.payments.adapter.in.rest.dto.models.ReceiptDto;
import com.manager.payments.adapter.in.rest.dto.models.SubscriptionDto;
import com.manager.payments.adapter.in.rest.dto.request.CreatePlayerRequestDTO;
import com.manager.payments.adapter.in.rest.dto.request.UpdatePlayerRequestDTO;
import com.manager.payments.adapter.out.persistence.players.PlayerMapper;
import com.manager.payments.adapter.out.persistence.receipts.ReceiptMapper;
import com.manager.payments.adapter.out.persistence.subscriptions.SubscriptionMapper;
import com.manager.payments.application.port.in.players.*;
import com.manager.payments.application.port.in.subscriptions.FindSubscriptionUseCase;
import com.manager.payments.model.players.Category;
import com.manager.payments.model.players.Player;
import com.manager.payments.model.players.PlayerGender;
import com.manager.payments.model.players.PlayerStatus;
import com.manager.payments.model.receipts.Receipt;
import com.manager.payments.model.receipts.ReceiptStatus;
import com.manager.payments.model.subscriptions.Subscription;
import com.manager.payments.model.subscriptions.SubscriptionStatus;
import com.manager.shared.response.ErrorResponse;
import com.manager.shared.response.PageResponse;
import com.manager.shared.response.ResponseDto;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springdoc.core.annotations.ParameterObject;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.web.SortDefault;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.net.URI;
import java.util.UUID;

@Tag(name = "Players", description = "Players management endpoints")
@RestController
@RequestMapping("/v1/players")
@RequiredArgsConstructor
@PreAuthorize("hasAnyRole('ADMIN', 'COACH')")
public class PlayerController {

    private final CreatePlayerUseCase createPlayerUseCase;
    private final PlayerMapper playerMapper;
    private final ReceiptMapper receiptMapper;
    private final SubscriptionMapper subscriptionMapper;
    private final UpdatePlayerUseCase updatePlayerUseCase;
    private final FindPlayerUseCase findPlayerUseCase;
    private final GetPlayerReceiptsUseCase getPlayerReceiptsUseCase;
    private final DeletePlayerUseCase deletePlayerUseCase;
    private final FindSubscriptionUseCase findSubscriptionUseCase;

    @Operation(summary = "Get all players", description = "Supports pagination and query searching for personal ID, " +
            "name and surname. Optional filters: hasPendingReceipt (players with at least one pending receipt), " +
            "withoutPaymentAssigned (players with no payment assigned), hasOverdueReceipt (players with at least one " +
            "overdue receipt), category, gender, and status.")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "List of players", useReturnTypeSchema = true)
    })
    @GetMapping
    public ResponseEntity<PageResponse<PlayerDto>> findAll(@RequestParam(name = "query", required = false,
                                                                       defaultValue = "") String query,
                                                           @RequestParam(name = "category", required = false) Category category,
                                                           @RequestParam(name = "gender", required = false) PlayerGender gender,
                                                           @RequestParam(name = "status", required = false) PlayerStatus status,
                                                           @RequestParam(name = "hasPendingReceipt",
                                                                   required = false) Boolean hasPendingReceipt,
                                                           @RequestParam(name = "withoutPaymentAssigned", required =
                                                                   false) Boolean withoutPaymentAssigned,
                                                           @RequestParam(name = "hasOverdueReceipt",
                                                                   required = false) Boolean hasOverdueReceipt,
                                                           @ParameterObject Pageable pageable) {
        Page<Player> players = findPlayerUseCase.findAll(query, category, gender, status, hasPendingReceipt,
                withoutPaymentAssigned, hasOverdueReceipt, pageable);
        return ResponseEntity.ok(PageResponse.of(players.map(playerMapper::toPlayerDto)));
    }

    @Operation(summary = "Get player by id")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Player found", useReturnTypeSchema = true),
            @ApiResponse(responseCode = "404", description = "Player not found",
                    content = @Content(mediaType = "application/json", schema = @Schema(implementation =
                            ErrorResponse.class)))
    })
    @PreAuthorize("@authz.canRetrievePlayerData(#playerId)")
    @GetMapping("/{playerId}")
    public ResponseEntity<ResponseDto<PlayerDto>> getPlayer(@PathVariable("playerId") UUID playerId) {
        Player player = findPlayerUseCase.findById(playerId);
        return ResponseEntity.ok(new ResponseDto<>(playerMapper.toPlayerDto(player)));
    }

    @Operation(summary = "Get a player's receipts")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Player's receipts", useReturnTypeSchema = true),
            @ApiResponse(responseCode = "404", description = "Player not found",
                    content = @Content(mediaType = "application/json", schema = @Schema(implementation =
                            ErrorResponse.class)))
    })
    @PreAuthorize("@authz.canRetrievePlayerData(#playerId)")
    @GetMapping("/{playerId}/receipts")
    public ResponseEntity<PageResponse<ReceiptDto>> getPlayerReceipts(@PathVariable("playerId") UUID playerId,
                                                                      @RequestParam(name = "status",
                                                                              required = false) ReceiptStatus status,
                                                                      @ParameterObject Pageable pageable) {
        Page<Receipt> receipts = getPlayerReceiptsUseCase.getPlayerReceipts(playerId, status, pageable);
        return ResponseEntity.ok(PageResponse.of(receipts.map(receiptMapper::toReceiptDto)));
    }

    @Operation(summary = "Get a player's subscriptions", description = "Supports pagination and filtering by " +
            "status. Sorted by start date, newest first, unless another order is given")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Player's subscriptions", useReturnTypeSchema = true),
            @ApiResponse(responseCode = "400", description = "Invalid player id or status",
                    content = @Content(mediaType = "application/json", schema = @Schema(implementation =
                            ErrorResponse.class))),
            @ApiResponse(responseCode = "403", description = "The player does not belong to the current user",
                    content = @Content(mediaType = "application/json", schema = @Schema(implementation =
                            ErrorResponse.class))),
            @ApiResponse(responseCode = "404", description = "Player not found",
                    content = @Content(mediaType = "application/json", schema = @Schema(implementation =
                            ErrorResponse.class)))
    })
    @PreAuthorize("@authz.canRetrievePlayerData(#playerId)")
    @GetMapping("/{playerId}/subscriptions")
    public ResponseEntity<PageResponse<SubscriptionDto>> getPlayerSubscriptions(@PathVariable("playerId") UUID playerId,
                                                                                @RequestParam(name = "status",
                                                                                        required = false) SubscriptionStatus status,
                                                                                @ParameterObject
                                                                                @SortDefault(sort = {"startDate", "id"},
                                                                                        direction = Sort.Direction.DESC) Pageable pageable) {
        Page<Subscription> subscriptions = findSubscriptionUseCase.findByPlayerIdAndStatus(playerId, status, pageable);
        return ResponseEntity.ok(PageResponse.of(subscriptions.map(subscriptionMapper::toSubscriptionDto)));
    }

    @Operation(summary = "Create a new player")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "201", description = "Player created", useReturnTypeSchema = true),
            @ApiResponse(responseCode = "409", description = "Player already exists",
                    content = @Content(mediaType = "application/json",
                            schema = @Schema(implementation = ErrorResponse.class)))
    })
    @PostMapping
    public ResponseEntity<ResponseDto<PlayerDto>> createPlayer(@Valid @RequestBody CreatePlayerRequestDTO requestDTO) {
        Player newPlayer = createPlayerUseCase.createPlayer(requestDTO);
        return ResponseEntity.created(URI.create("/v1/players/" + newPlayer.id())).body(new ResponseDto<>(playerMapper.toPlayerDto(newPlayer)));
    }

    @Operation(summary = "Delete player")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Player deleted",
                    useReturnTypeSchema = true),
            @ApiResponse(responseCode = "404", description = "Player not found",
                    content = @Content(mediaType = "application/json", schema = @Schema(implementation =
                            ErrorResponse.class))),
    })
    @DeleteMapping("/{playerId}")
    public ResponseEntity<ResponseDto<String>> deletePlayer(@PathVariable("playerId") UUID playerId) {
        deletePlayerUseCase.deleteById(playerId);
        return ResponseEntity.ok(new ResponseDto<>("Player with id " + playerId + " was " +
                "deleted"));
    }

    @Operation(summary = "Update player data")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Player updated", useReturnTypeSchema = true),
            @ApiResponse(responseCode = "404", description = "Player not found", content = @Content(mediaType =
                    "application/json", schema = @Schema(implementation =
                    ErrorResponse.class)))
    })
    @PutMapping("/{playerId}")
    public ResponseEntity<ResponseDto<PlayerDto>> updatePlayer(@PathVariable("playerId") UUID playerId,
                                                               @Valid @RequestBody UpdatePlayerRequestDTO requestDTO) {
        Player updatedPlayer = updatePlayerUseCase.updatePlayer(playerId, requestDTO);
        return ResponseEntity.ok(new ResponseDto<>(playerMapper.toPlayerDto(updatedPlayer)));
    }
}
