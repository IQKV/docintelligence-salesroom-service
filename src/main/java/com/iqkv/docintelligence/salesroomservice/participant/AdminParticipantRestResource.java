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
import java.util.UUID;

import com.iqkv.docintelligence.salesroomservice.infrastructure.security.JwtClaimNames;
import com.iqkv.docintelligence.salesroomservice.participant.dto.ParticipantDtos;
import com.iqkv.foundation.tenancy.TenantContext;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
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
 * Platform-admin CRUD over a tenant board's participants
 * ({@code /api/v1/salesroom/admin/{tenantKey}/boards/{boardId}/participants}).
 *
 * <p>Requests are scoped to the tenant named in {@code {tenantKey}}: the controller sets
 * {@code TenantContext} so queries route to {@code t_{tenantKey}}. The path is under
 * {@code /admin/}, so {@code TenantExtractionFilter} does not run and {@code SecurityConfig}
 * enforces {@code PLATFORM_ADMIN}. Mutations bypass the creator-ownership check.
 */
@RestController
@RequestMapping("/api/v1/salesroom/admin/{tenantKey}/boards/{boardId}/participants")
@Tag(name = "Admin Salesroom Participants", description = "Platform-admin CRUD over tenant board participants")
@SecurityRequirement(name = "bearerAuth")
@PreAuthorize("hasAuthority('PLATFORM_ADMIN')")
public class AdminParticipantRestResource {

  private final ParticipantService service;

  public AdminParticipantRestResource(final ParticipantService service) {
    this.service = service;
  }

  @GetMapping
  @Operation(summary = "List participants on a tenant board (platform admin)")
  @ApiResponses({
      @ApiResponse(responseCode = "200", description = "Participant list",
                   content = @Content(schema = @Schema(implementation = ParticipantDtos.ParticipantListResponse.class))),
      @ApiResponse(responseCode = "401", description = "Missing or invalid JWT", content = @Content),
      @ApiResponse(responseCode = "403", description = "Access denied — PLATFORM_ADMIN authority required", content = @Content),
      @ApiResponse(responseCode = "404", description = "Board not found", content = @Content)
  })
  public ResponseEntity<ParticipantDtos.ParticipantListResponse> list(
      @Parameter(description = "8-char tenant key") @PathVariable final String tenantKey,
      @Parameter(description = "Board UUID") @PathVariable final UUID boardId) {
    try {
      TenantContext.setCurrentTenant(tenantKey);
      return ResponseEntity.ok(service.listByBoard(boardId));
    } finally {
      TenantContext.clear();
    }
  }

  @GetMapping("/count")
  @Operation(summary = "Count participants on a tenant board (platform admin)")
  @ApiResponses({
      @ApiResponse(responseCode = "200", description = "Participant count",
                   content = @Content(schema = @Schema(implementation = ParticipantDtos.ParticipantCountResponse.class))),
      @ApiResponse(responseCode = "401", description = "Missing or invalid JWT", content = @Content),
      @ApiResponse(responseCode = "403", description = "Access denied — PLATFORM_ADMIN authority required", content = @Content),
      @ApiResponse(responseCode = "404", description = "Board not found", content = @Content)
  })
  public ResponseEntity<ParticipantDtos.ParticipantCountResponse> count(
      @Parameter(description = "8-char tenant key") @PathVariable final String tenantKey,
      @Parameter(description = "Board UUID") @PathVariable final UUID boardId) {
    try {
      TenantContext.setCurrentTenant(tenantKey);
      return ResponseEntity.ok(service.countByBoard(boardId));
    } finally {
      TenantContext.clear();
    }
  }

  @GetMapping("/{id}")
  @Operation(summary = "Get a participant (platform admin)")
  @ApiResponses({
      @ApiResponse(responseCode = "200", description = "Participant found",
                   content = @Content(schema = @Schema(implementation = ParticipantDtos.ParticipantResponse.class))),
      @ApiResponse(responseCode = "401", description = "Missing or invalid JWT", content = @Content),
      @ApiResponse(responseCode = "403", description = "Access denied — PLATFORM_ADMIN authority required", content = @Content),
      @ApiResponse(responseCode = "404", description = "Participant not found in this board", content = @Content)
  })
  public ResponseEntity<ParticipantDtos.ParticipantResponse> getById(
      @Parameter(description = "8-char tenant key") @PathVariable final String tenantKey,
      @Parameter(description = "Board UUID") @PathVariable final UUID boardId,
      @Parameter(description = "Participant UUID") @PathVariable final UUID id) {
    try {
      TenantContext.setCurrentTenant(tenantKey);
      return ResponseEntity.ok(service.getById(boardId, id));
    } finally {
      TenantContext.clear();
    }
  }

  @PostMapping
  @Operation(summary = "Add a participant to a tenant board (platform admin)")
  @ApiResponses({
      @ApiResponse(responseCode = "201", description = "Participant created",
                   content = @Content(schema = @Schema(implementation = ParticipantDtos.ParticipantResponse.class))),
      @ApiResponse(responseCode = "400", description = "Request validation failed", content = @Content),
      @ApiResponse(responseCode = "401", description = "Missing or invalid JWT", content = @Content),
      @ApiResponse(responseCode = "403", description = "Access denied — PLATFORM_ADMIN authority required", content = @Content),
      @ApiResponse(responseCode = "404", description = "Board not found", content = @Content)
  })
  public ResponseEntity<ParticipantDtos.ParticipantResponse> create(
      @Parameter(description = "8-char tenant key") @PathVariable final String tenantKey,
      @AuthenticationPrincipal final Jwt jwt,
      @Parameter(description = "Board UUID") @PathVariable final UUID boardId,
      @Valid @RequestBody final ParticipantDtos.ParticipantCreateRequest request) {
    try {
      TenantContext.setCurrentTenant(tenantKey);
      return ResponseEntity.status(HttpStatus.CREATED)
          .body(service.create(boardId, request, callerId(jwt), true));
    } finally {
      TenantContext.clear();
    }
  }

  @PatchMapping("/{id}")
  @Operation(summary = "Partially update a participant (platform admin)")
  @ApiResponses({
      @ApiResponse(responseCode = "200", description = "Participant updated",
                   content = @Content(schema = @Schema(implementation = ParticipantDtos.ParticipantResponse.class))),
      @ApiResponse(responseCode = "401", description = "Missing or invalid JWT", content = @Content),
      @ApiResponse(responseCode = "403", description = "Access denied — PLATFORM_ADMIN authority required", content = @Content),
      @ApiResponse(responseCode = "404", description = "Participant not found in this board", content = @Content)
  })
  public ResponseEntity<ParticipantDtos.ParticipantResponse> patch(
      @Parameter(description = "8-char tenant key") @PathVariable final String tenantKey,
      @AuthenticationPrincipal final Jwt jwt,
      @Parameter(description = "Board UUID") @PathVariable final UUID boardId,
      @Parameter(description = "Participant UUID") @PathVariable final UUID id,
      @RequestBody final ParticipantDtos.ParticipantPatchRequest request) {
    try {
      TenantContext.setCurrentTenant(tenantKey);
      return ResponseEntity.ok(service.patch(boardId, id, request, callerId(jwt), true));
    } finally {
      TenantContext.clear();
    }
  }

  @DeleteMapping("/{id}")
  @Operation(summary = "Remove a participant from a tenant board (platform admin)")
  @ApiResponses({
      @ApiResponse(responseCode = "204", description = "Participant removed", content = @Content),
      @ApiResponse(responseCode = "401", description = "Missing or invalid JWT", content = @Content),
      @ApiResponse(responseCode = "403", description = "Access denied — PLATFORM_ADMIN authority required", content = @Content),
      @ApiResponse(responseCode = "404", description = "Participant not found in this board", content = @Content)
  })
  public ResponseEntity<Void> delete(
      @Parameter(description = "8-char tenant key") @PathVariable final String tenantKey,
      @AuthenticationPrincipal final Jwt jwt,
      @Parameter(description = "Board UUID") @PathVariable final UUID boardId,
      @Parameter(description = "Participant UUID") @PathVariable final UUID id) {
    try {
      TenantContext.setCurrentTenant(tenantKey);
      service.delete(boardId, id, callerId(jwt), true);
      return ResponseEntity.noContent().build();
    } finally {
      TenantContext.clear();
    }
  }

  private static UUID callerId(final Jwt jwt) {
    return UUID.fromString(jwt.getClaimAsString(JwtClaimNames.USER_ID));
  }
}
