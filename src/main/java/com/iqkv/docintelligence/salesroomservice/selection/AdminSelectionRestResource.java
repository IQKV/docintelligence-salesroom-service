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

package com.iqkv.docintelligence.salesroomservice.selection;

import jakarta.validation.Valid;
import java.util.UUID;

import com.iqkv.docintelligence.salesroomservice.infrastructure.security.JwtClaimNames;
import com.iqkv.docintelligence.salesroomservice.selection.dto.SelectionDtos;
import com.iqkv.foundation.tenancy.TenantContext;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * Platform-admin CRUD over a tenant board's venue selections
 * ({@code /api/v1/salesroom/admin/{tenantKey}/boards/{boardId}/selections}).
 *
 * <p>Requests are scoped to the tenant named in {@code {tenantKey}} via {@code TenantContext}.
 * The path is under {@code /admin/}, so {@code TenantExtractionFilter} does not run and
 * {@code SecurityConfig} enforces {@code PLATFORM_ADMIN}. Upserts bypass the creator-ownership
 * check.
 */
@RestController
@RequestMapping("/api/v1/salesroom/admin/{tenantKey}/boards/{boardId}/selections")
@Tag(name = "Admin Salesroom Selections", description = "Platform-admin CRUD over tenant board selections")
@SecurityRequirement(name = "bearerAuth")
@PreAuthorize("hasAuthority('PLATFORM_ADMIN')")
public class AdminSelectionRestResource {

  private final SelectionService service;

  public AdminSelectionRestResource(final SelectionService service) {
    this.service = service;
  }

  @GetMapping
  @Operation(summary = "List all selections for a tenant board (platform admin)")
  @ApiResponses({
      @ApiResponse(responseCode = "200", description = "Selection list",
                   content = @Content(schema = @Schema(implementation = SelectionDtos.SelectionListResponse.class))),
      @ApiResponse(responseCode = "401", description = "Missing or invalid JWT", content = @Content),
      @ApiResponse(responseCode = "403", description = "Access denied — PLATFORM_ADMIN authority required", content = @Content),
      @ApiResponse(responseCode = "404", description = "Board not found", content = @Content)
  })
  public ResponseEntity<SelectionDtos.SelectionListResponse> listByBoard(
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
  @Operation(summary = "Count selections on a tenant board (platform admin)")
  @ApiResponses({
      @ApiResponse(responseCode = "200", description = "Selection count",
                   content = @Content(schema = @Schema(implementation = SelectionDtos.SelectionCountResponse.class))),
      @ApiResponse(responseCode = "401", description = "Missing or invalid JWT", content = @Content),
      @ApiResponse(responseCode = "403", description = "Access denied — PLATFORM_ADMIN authority required", content = @Content),
      @ApiResponse(responseCode = "404", description = "Board not found", content = @Content)
  })
  public ResponseEntity<SelectionDtos.SelectionCountResponse> countByBoard(
      @Parameter(description = "8-char tenant key") @PathVariable final String tenantKey,
      @Parameter(description = "Board UUID") @PathVariable final UUID boardId) {
    try {
      TenantContext.setCurrentTenant(tenantKey);
      return ResponseEntity.ok(service.countByBoard(boardId));
    } finally {
      TenantContext.clear();
    }
  }

  @PostMapping
  @Operation(summary = "Upsert a venue selection (platform admin)",
             description = "State must be one of FAVOURITE, MAYBE, REJECTED, CHOSEN. The board "
                           + "venue and the participant must both belong to the board in the path.")
  @ApiResponses({
      @ApiResponse(responseCode = "200", description = "Selection upserted",
                   content = @Content(schema = @Schema(implementation = SelectionDtos.SelectionResponse.class))),
      @ApiResponse(responseCode = "400", description = "Validation failed, unknown venue/participant, or invalid state", content = @Content),
      @ApiResponse(responseCode = "401", description = "Missing or invalid JWT", content = @Content),
      @ApiResponse(responseCode = "403", description = "Access denied — PLATFORM_ADMIN authority required", content = @Content),
      @ApiResponse(responseCode = "404", description = "Board not found", content = @Content)
  })
  public ResponseEntity<SelectionDtos.SelectionResponse> upsert(
      @Parameter(description = "8-char tenant key") @PathVariable final String tenantKey,
      @AuthenticationPrincipal final Jwt jwt,
      @Parameter(description = "Board UUID") @PathVariable final UUID boardId,
      @Valid @RequestBody final SelectionDtos.SelectionUpsertRequest request) {
    try {
      TenantContext.setCurrentTenant(tenantKey);
      return ResponseEntity.ok(service.upsert(boardId, request, callerId(jwt), true));
    } finally {
      TenantContext.clear();
    }
  }

  private static UUID callerId(final Jwt jwt) {
    return UUID.fromString(jwt.getClaimAsString(JwtClaimNames.USER_ID));
  }
}
