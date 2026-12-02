/*
 * Copyright 2026 iQKV Foundation Team.
 *
 * Licensed under the Apache License, Version 2.0 (the "License");
 * you may not use this file except in compliance with the License.
 * You may obtain a copy of the License at
 *
 *     http://www.apache.org/licenses/LICENSE-2.0
 *
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS,
 * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 * See the License for the specific language governing permissions and
 * limitations under the License.
 */

package com.iqkv.docintelligence.salesroomservice.participant;

import jakarta.validation.Valid;
import java.util.List;
import java.util.UUID;

import com.iqkv.docintelligence.salesroomservice.infrastructure.security.JwtClaimNames;
import com.iqkv.docintelligence.salesroomservice.participant.dto.ParticipantDtos;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.enums.ParameterIn;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * Tenant-facing REST surface for salesroom participants
 * ({@code /api/v1/salesroom/boards/{boardId}/participants}).
 *
 * <p>Listing is open to any tenant member. Mutations require the caller to be the board's
 * creator; TENANT_OWNER and ADMIN callers may mutate any board's participants.
 * Participant rows resolve strictly within the path's board.
 */
@RestController
@RequestMapping("/api/v1/salesroom/boards/{boardId}/participants")
@Tag(name = "Salesroom Participants", description = "Client-side participants on a salesroom board")
@SecurityRequirement(name = "bearerAuth")
public class ParticipantRestResource {

  private final ParticipantService service;

  public ParticipantRestResource(final ParticipantService service) {
    this.service = service;
  }

  @GetMapping
  @PreAuthorize("hasAnyAuthority('MEMBER', 'TENANT_OWNER', 'ADMIN')")
  @Operation(summary = "List participants on a board")
  @Parameter(name = "X-Tenant-ID", in = ParameterIn.HEADER, required = false)
  @ApiResponses({
      @ApiResponse(responseCode = "200", description = "Participant list",
                   content = @Content(schema = @Schema(implementation = ParticipantDtos.ParticipantListResponse.class))),
      @ApiResponse(responseCode = "401", description = "Missing or invalid JWT", content = @Content),
      @ApiResponse(responseCode = "403", description = "Access denied", content = @Content),
      @ApiResponse(responseCode = "404", description = "Board not found", content = @Content)
  })
  public ResponseEntity<ParticipantDtos.ParticipantListResponse> list(
      @Parameter(description = "Board UUID") @PathVariable final UUID boardId) {
    return ResponseEntity.ok(service.listByBoard(boardId));
  }

  @GetMapping("/count")
  @PreAuthorize("hasAnyAuthority('MEMBER', 'TENANT_OWNER', 'ADMIN')")
  @Operation(summary = "Count participants on a board")
  @Parameter(name = "X-Tenant-ID", in = ParameterIn.HEADER, required = false)
  @ApiResponses({
      @ApiResponse(responseCode = "200", description = "Participant count",
                   content = @Content(schema = @Schema(implementation = ParticipantDtos.ParticipantCountResponse.class))),
      @ApiResponse(responseCode = "401", description = "Missing or invalid JWT", content = @Content),
      @ApiResponse(responseCode = "403", description = "Access denied", content = @Content),
      @ApiResponse(responseCode = "404", description = "Board not found", content = @Content)
  })
  public ResponseEntity<ParticipantDtos.ParticipantCountResponse> count(
      @Parameter(description = "Board UUID") @PathVariable final UUID boardId) {
    return ResponseEntity.ok(service.countByBoard(boardId));
  }

  @GetMapping("/{id}")
  @PreAuthorize("hasAnyAuthority('MEMBER', 'TENANT_OWNER', 'ADMIN')")
  @Operation(summary = "Get a participant")
  @Parameter(name = "X-Tenant-ID", in = ParameterIn.HEADER, required = false)
  @ApiResponses({
      @ApiResponse(responseCode = "200", description = "Participant found",
                   content = @Content(schema = @Schema(implementation = ParticipantDtos.ParticipantResponse.class))),
      @ApiResponse(responseCode = "401", description = "Missing or invalid JWT", content = @Content),
      @ApiResponse(responseCode = "403", description = "Access denied", content = @Content),
      @ApiResponse(responseCode = "404", description = "Participant not found in this board", content = @Content)
  })
  public ResponseEntity<ParticipantDtos.ParticipantResponse> getById(
      @PathVariable final UUID boardId,
      @Parameter(description = "Participant UUID") @PathVariable final UUID id) {
    return ResponseEntity.ok(service.getById(boardId, id));
  }

  @PostMapping
  @PreAuthorize("hasAnyAuthority('MEMBER', 'TENANT_OWNER', 'ADMIN')")
  @Operation(summary = "Add a participant to a board (creator or owner/admin only)")
  @Parameter(name = "X-Tenant-ID", in = ParameterIn.HEADER, required = false)
  @ApiResponses({
      @ApiResponse(responseCode = "201", description = "Participant created",
                   content = @Content(schema = @Schema(implementation = ParticipantDtos.ParticipantResponse.class))),
      @ApiResponse(responseCode = "400", description = "Validation failed", content = @Content),
      @ApiResponse(responseCode = "401", description = "Missing or invalid JWT", content = @Content),
      @ApiResponse(responseCode = "403", description = "Access denied — not the board creator", content = @Content),
      @ApiResponse(responseCode = "404", description = "Board not found", content = @Content)
  })
  public ResponseEntity<ParticipantDtos.ParticipantResponse> create(
      @AuthenticationPrincipal final Jwt jwt,
      @PathVariable final UUID boardId,
      @Valid @RequestBody final ParticipantDtos.ParticipantCreateRequest request) {
    return ResponseEntity.status(HttpStatus.CREATED)
        .body(service.create(boardId, request, callerId(jwt), canEditAny(jwt)));
  }

  @PatchMapping("/{id}")
  @PreAuthorize("hasAnyAuthority('MEMBER', 'TENANT_OWNER', 'ADMIN')")
  @Operation(summary = "Partially update a participant (creator or owner/admin only)")
  @Parameter(name = "X-Tenant-ID", in = ParameterIn.HEADER, required = false)
  @ApiResponses({
      @ApiResponse(responseCode = "200", description = "Participant updated",
                   content = @Content(schema = @Schema(implementation = ParticipantDtos.ParticipantResponse.class))),
      @ApiResponse(responseCode = "401", description = "Missing or invalid JWT", content = @Content),
      @ApiResponse(responseCode = "403", description = "Access denied — not the board creator", content = @Content),
      @ApiResponse(responseCode = "404", description = "Participant not found in this board", content = @Content)
  })
  public ResponseEntity<ParticipantDtos.ParticipantResponse> patch(
      @AuthenticationPrincipal final Jwt jwt,
      @PathVariable final UUID boardId,
      @Parameter(description = "Participant UUID") @PathVariable final UUID id,
      @RequestBody final ParticipantDtos.ParticipantPatchRequest request) {
    return ResponseEntity.ok(service.patch(boardId, id, request, callerId(jwt), canEditAny(jwt)));
  }

  @DeleteMapping("/{id}")
  @PreAuthorize("hasAnyAuthority('TENANT_OWNER', 'ADMIN')")
  @Operation(summary = "Remove a participant from a board (creator or owner/admin only)")
  @Parameter(name = "X-Tenant-ID", in = ParameterIn.HEADER, required = false)
  @ApiResponses({
      @ApiResponse(responseCode = "204", description = "Participant removed", content = @Content),
      @ApiResponse(responseCode = "401", description = "Missing or invalid JWT", content = @Content),
      @ApiResponse(responseCode = "403", description = "Access denied — not the board creator", content = @Content),
      @ApiResponse(responseCode = "404", description = "Participant not found in this board", content = @Content)
  })
  public ResponseEntity<Void> delete(
      @AuthenticationPrincipal final Jwt jwt,
      @PathVariable final UUID boardId,
      @Parameter(description = "Participant UUID") @PathVariable final UUID id) {
    service.delete(boardId, id, callerId(jwt), canEditAny(jwt));
    return ResponseEntity.noContent().build();
  }

  private static UUID callerId(final Jwt jwt) {
    return UUID.fromString(jwt.getClaimAsString(JwtClaimNames.USER_ID));
  }

  /** Tenant owners and admins may mutate any board's participants. */
  private static boolean canEditAny(final Jwt jwt) {
    final List<String> authorities = jwt.getClaimAsStringList(JwtClaimNames.AUTHORITIES);
    return authorities != null
        && (authorities.contains("TENANT_OWNER") || authorities.contains("ADMIN"));
  }
}
