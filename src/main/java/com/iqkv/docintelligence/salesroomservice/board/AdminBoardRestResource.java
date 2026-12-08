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

package com.iqkv.docintelligence.salesroomservice.board;

import jakarta.validation.Valid;
import java.util.UUID;

import com.iqkv.docintelligence.salesroomservice.board.dto.BoardDtos;
import com.iqkv.docintelligence.salesroomservice.infrastructure.security.JwtClaimNames;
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
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

/**
 * Platform-admin CRUD over tenant salesroom boards
 * ({@code /api/v1/salesroom/admin/{tenantKey}/boards}).
 *
 * <p>Every request is scoped to the tenant named in the {@code {tenantKey}} path variable — the
 * controller sets {@code TenantContext} from it so the {@code MyBatisSchemaInterceptor} routes
 * queries to {@code t_{tenantKey}}. The path is under {@code /admin/}, so
 * {@code TenantExtractionFilter} does not run and {@code SecurityConfig} enforces the
 * {@code PLATFORM_ADMIN} authority. Unlike the tenant surface, mutations bypass the
 * creator-ownership check — the platform admin may act on any board in the tenant.
 */
@RestController
@RequestMapping("/api/v1/salesroom/admin/{tenantKey}/boards")
@Tag(name = "Admin Salesroom Boards", description = "Platform-admin CRUD over tenant salesroom boards")
@SecurityRequirement(name = "bearerAuth")
@PreAuthorize("hasAuthority('PLATFORM_ADMIN')")
public class AdminBoardRestResource {

  private final BoardService service;

  public AdminBoardRestResource(final BoardService service) {
    this.service = service;
  }

  @GetMapping
  @Operation(summary = "List tenant boards (platform admin)",
             description = "Returns every board in the tenant schema, most recently updated first. "
                           + "Optionally filters by status.")
  @ApiResponses({
      @ApiResponse(responseCode = "200", description = "Board list",
                   content = @Content(schema = @Schema(implementation = BoardDtos.BoardListResponse.class))),
      @ApiResponse(responseCode = "401", description = "Missing or invalid JWT", content = @Content),
      @ApiResponse(responseCode = "403", description = "Access denied — PLATFORM_ADMIN authority required", content = @Content)
  })
  public ResponseEntity<BoardDtos.BoardListResponse> list(
      @Parameter(description = "8-char tenant key") @PathVariable final String tenantKey,
      @RequestParam(required = false) final String status,
      @RequestParam(defaultValue = "20") final int limit,
      @RequestParam(defaultValue = "0") final int offset) {
    try {
      TenantContext.setCurrentTenant(tenantKey);
      return ResponseEntity.ok(service.listByTenant(status, limit, offset));
    } finally {
      TenantContext.clear();
    }
  }

  @GetMapping("/count")
  @Operation(summary = "Count tenant boards (platform admin)",
             description = "Counts every board in the tenant schema, independent of creator. "
                           + "Optionally filters by status.")
  @ApiResponses({
      @ApiResponse(responseCode = "200", description = "Board count",
                   content = @Content(schema = @Schema(implementation = BoardDtos.BoardCountResponse.class))),
      @ApiResponse(responseCode = "401", description = "Missing or invalid JWT", content = @Content),
      @ApiResponse(responseCode = "403", description = "Access denied — PLATFORM_ADMIN authority required", content = @Content)
  })
  public ResponseEntity<BoardDtos.BoardCountResponse> count(
      @Parameter(description = "8-char tenant key") @PathVariable final String tenantKey,
      @RequestParam(required = false) final String status) {
    try {
      TenantContext.setCurrentTenant(tenantKey);
      return ResponseEntity.ok(service.countByTenant(status));
    } finally {
      TenantContext.clear();
    }
  }

  @GetMapping("/{id}")
  @Operation(summary = "Get a tenant board (platform admin)",
             description = "Returns the given tenant board. Responds 404 when the board does not exist.")
  @ApiResponses({
      @ApiResponse(responseCode = "200", description = "Board found",
                   content = @Content(schema = @Schema(implementation = BoardDtos.BoardResponse.class))),
      @ApiResponse(responseCode = "401", description = "Missing or invalid JWT", content = @Content),
      @ApiResponse(responseCode = "403", description = "Access denied — PLATFORM_ADMIN authority required", content = @Content),
      @ApiResponse(responseCode = "404", description = "Board not found", content = @Content)
  })
  public ResponseEntity<BoardDtos.BoardResponse> getById(
      @Parameter(description = "8-char tenant key") @PathVariable final String tenantKey,
      @Parameter(description = "Board UUID") @PathVariable final UUID id) {
    try {
      TenantContext.setCurrentTenant(tenantKey);
      return ResponseEntity.ok(service.getById(id));
    } finally {
      TenantContext.clear();
    }
  }

  @PostMapping
  @Operation(summary = "Create a tenant board (platform admin)",
             description = "Creates a board in the tenant schema, owned by the calling platform admin.")
  @ApiResponses({
      @ApiResponse(responseCode = "201", description = "Board created",
                   content = @Content(schema = @Schema(implementation = BoardDtos.BoardResponse.class))),
      @ApiResponse(responseCode = "400", description = "Request validation failed", content = @Content),
      @ApiResponse(responseCode = "401", description = "Missing or invalid JWT", content = @Content),
      @ApiResponse(responseCode = "403", description = "Access denied — PLATFORM_ADMIN authority required", content = @Content)
  })
  public ResponseEntity<BoardDtos.BoardResponse> create(
      @Parameter(description = "8-char tenant key") @PathVariable final String tenantKey,
      @AuthenticationPrincipal final Jwt jwt,
      @Valid @RequestBody final BoardDtos.BoardCreateRequest request) {
    try {
      TenantContext.setCurrentTenant(tenantKey);
      // Platform-admin creates bypass the tenant plan quota; a null plan code resolves to unlimited.
      return ResponseEntity.status(HttpStatus.CREATED).body(service.create(request, callerId(jwt), null));
    } finally {
      TenantContext.clear();
    }
  }

  @PatchMapping("/{id}")
  @Operation(summary = "Partially update a tenant board (platform admin)",
             description = "Only the fields present in the request are overwritten. Rejected with "
                           + "400 when the board is APPROVED or ARCHIVED.")
  @ApiResponses({
      @ApiResponse(responseCode = "200", description = "Board updated",
                   content = @Content(schema = @Schema(implementation = BoardDtos.BoardResponse.class))),
      @ApiResponse(responseCode = "400", description = "Board is APPROVED or ARCHIVED", content = @Content),
      @ApiResponse(responseCode = "401", description = "Missing or invalid JWT", content = @Content),
      @ApiResponse(responseCode = "403", description = "Access denied — PLATFORM_ADMIN authority required", content = @Content),
      @ApiResponse(responseCode = "404", description = "Board not found", content = @Content)
  })
  public ResponseEntity<BoardDtos.BoardResponse> patch(
      @Parameter(description = "8-char tenant key") @PathVariable final String tenantKey,
      @AuthenticationPrincipal final Jwt jwt,
      @Parameter(description = "Board UUID") @PathVariable final UUID id,
      @RequestBody final BoardDtos.BoardPatchRequest request) {
    try {
      TenantContext.setCurrentTenant(tenantKey);
      return ResponseEntity.ok(service.patch(id, request, callerId(jwt), true));
    } finally {
      TenantContext.clear();
    }
  }

  @DeleteMapping("/{id}")
  @Operation(summary = "Delete a tenant board (platform admin)",
             description = "Permanently deletes the board and its venues. Responds 404 when the "
                           + "board does not exist.")
  @ApiResponses({
      @ApiResponse(responseCode = "204", description = "Board deleted", content = @Content),
      @ApiResponse(responseCode = "401", description = "Missing or invalid JWT", content = @Content),
      @ApiResponse(responseCode = "403", description = "Access denied — PLATFORM_ADMIN authority required", content = @Content),
      @ApiResponse(responseCode = "404", description = "Board not found", content = @Content)
  })
  public ResponseEntity<Void> delete(
      @Parameter(description = "8-char tenant key") @PathVariable final String tenantKey,
      @AuthenticationPrincipal final Jwt jwt,
      @Parameter(description = "Board UUID") @PathVariable final UUID id) {
    try {
      TenantContext.setCurrentTenant(tenantKey);
      service.delete(id, callerId(jwt), true);
      return ResponseEntity.noContent().build();
    } finally {
      TenantContext.clear();
    }
  }

  // ─── Board venues ─────────────────────────────────────────────────────────

  @GetMapping("/{id}/venues")
  @Operation(summary = "List venues on a tenant board (platform admin)")
  @ApiResponses({
      @ApiResponse(responseCode = "200", description = "Venue list",
                   content = @Content(schema = @Schema(implementation = BoardDtos.BoardVenueListResponse.class))),
      @ApiResponse(responseCode = "401", description = "Missing or invalid JWT", content = @Content),
      @ApiResponse(responseCode = "403", description = "Access denied — PLATFORM_ADMIN authority required", content = @Content),
      @ApiResponse(responseCode = "404", description = "Board not found", content = @Content)
  })
  public ResponseEntity<BoardDtos.BoardVenueListResponse> listVenues(
      @Parameter(description = "8-char tenant key") @PathVariable final String tenantKey,
      @Parameter(description = "Board UUID") @PathVariable final UUID id) {
    try {
      TenantContext.setCurrentTenant(tenantKey);
      return ResponseEntity.ok(service.listVenues(id));
    } finally {
      TenantContext.clear();
    }
  }

  @GetMapping("/{id}/venues/count")
  @Operation(summary = "Count venues on a tenant board (platform admin)")
  @ApiResponses({
      @ApiResponse(responseCode = "200", description = "Board venue count",
                   content = @Content(schema = @Schema(implementation = BoardDtos.BoardVenueCountResponse.class))),
      @ApiResponse(responseCode = "401", description = "Missing or invalid JWT", content = @Content),
      @ApiResponse(responseCode = "403", description = "Access denied — PLATFORM_ADMIN authority required", content = @Content),
      @ApiResponse(responseCode = "404", description = "Board not found", content = @Content)
  })
  public ResponseEntity<BoardDtos.BoardVenueCountResponse> countVenues(
      @Parameter(description = "8-char tenant key") @PathVariable final String tenantKey,
      @Parameter(description = "Board UUID") @PathVariable final UUID id) {
    try {
      TenantContext.setCurrentTenant(tenantKey);
      return ResponseEntity.ok(service.countVenues(id));
    } finally {
      TenantContext.clear();
    }
  }

  @GetMapping("/{id}/venues/{boardVenueId}")
  @Operation(summary = "Get a board venue (platform admin)")
  @ApiResponses({
      @ApiResponse(responseCode = "200", description = "Board venue found",
                   content = @Content(schema = @Schema(implementation = BoardDtos.BoardVenueResponse.class))),
      @ApiResponse(responseCode = "401", description = "Missing or invalid JWT", content = @Content),
      @ApiResponse(responseCode = "403", description = "Access denied — PLATFORM_ADMIN authority required", content = @Content),
      @ApiResponse(responseCode = "404", description = "Board or board venue not found", content = @Content)
  })
  public ResponseEntity<BoardDtos.BoardVenueResponse> getVenue(
      @Parameter(description = "8-char tenant key") @PathVariable final String tenantKey,
      @Parameter(description = "Board UUID") @PathVariable final UUID id,
      @Parameter(description = "Board venue UUID") @PathVariable final UUID boardVenueId) {
    try {
      TenantContext.setCurrentTenant(tenantKey);
      return ResponseEntity.ok(service.getVenue(id, boardVenueId));
    } finally {
      TenantContext.clear();
    }
  }

  @PostMapping("/{id}/venues")
  @Operation(summary = "Add a venue to a tenant board (platform admin)")
  @ApiResponses({
      @ApiResponse(responseCode = "201", description = "Venue added",
                   content = @Content(schema = @Schema(implementation = BoardDtos.BoardVenueResponse.class))),
      @ApiResponse(responseCode = "400", description = "Duplicate venue or board is APPROVED/ARCHIVED", content = @Content),
      @ApiResponse(responseCode = "401", description = "Missing or invalid JWT", content = @Content),
      @ApiResponse(responseCode = "403", description = "Access denied — PLATFORM_ADMIN authority required", content = @Content),
      @ApiResponse(responseCode = "404", description = "Board not found", content = @Content)
  })
  public ResponseEntity<BoardDtos.BoardVenueResponse> addVenue(
      @Parameter(description = "8-char tenant key") @PathVariable final String tenantKey,
      @AuthenticationPrincipal final Jwt jwt,
      @Parameter(description = "Board UUID") @PathVariable final UUID id,
      @Valid @RequestBody final BoardDtos.BoardVenueAddRequest request) {
    try {
      TenantContext.setCurrentTenant(tenantKey);
      return ResponseEntity.status(HttpStatus.CREATED)
          .body(service.addVenue(id, request, callerId(jwt), true));
    } finally {
      TenantContext.clear();
    }
  }

  @PatchMapping("/{id}/venues/{boardVenueId}")
  @Operation(summary = "Partially update a board venue (platform admin)")
  @ApiResponses({
      @ApiResponse(responseCode = "200", description = "Venue updated",
                   content = @Content(schema = @Schema(implementation = BoardDtos.BoardVenueResponse.class))),
      @ApiResponse(responseCode = "400", description = "Board is APPROVED or ARCHIVED", content = @Content),
      @ApiResponse(responseCode = "401", description = "Missing or invalid JWT", content = @Content),
      @ApiResponse(responseCode = "403", description = "Access denied — PLATFORM_ADMIN authority required", content = @Content),
      @ApiResponse(responseCode = "404", description = "Board or board venue not found", content = @Content)
  })
  public ResponseEntity<BoardDtos.BoardVenueResponse> patchVenue(
      @Parameter(description = "8-char tenant key") @PathVariable final String tenantKey,
      @AuthenticationPrincipal final Jwt jwt,
      @Parameter(description = "Board UUID") @PathVariable final UUID id,
      @Parameter(description = "Board venue UUID") @PathVariable final UUID boardVenueId,
      @RequestBody final BoardDtos.BoardVenuePatchRequest request) {
    try {
      TenantContext.setCurrentTenant(tenantKey);
      return ResponseEntity.ok(service.patchVenue(id, boardVenueId, request, callerId(jwt), true));
    } finally {
      TenantContext.clear();
    }
  }

  @DeleteMapping("/{id}/venues/{boardVenueId}")
  @Operation(summary = "Remove a venue from a tenant board (platform admin)")
  @ApiResponses({
      @ApiResponse(responseCode = "204", description = "Venue removed", content = @Content),
      @ApiResponse(responseCode = "401", description = "Missing or invalid JWT", content = @Content),
      @ApiResponse(responseCode = "403", description = "Access denied — PLATFORM_ADMIN authority required", content = @Content),
      @ApiResponse(responseCode = "404", description = "Board or board venue not found", content = @Content)
  })
  public ResponseEntity<Void> removeVenue(
      @Parameter(description = "8-char tenant key") @PathVariable final String tenantKey,
      @AuthenticationPrincipal final Jwt jwt,
      @Parameter(description = "Board UUID") @PathVariable final UUID id,
      @Parameter(description = "Board venue UUID") @PathVariable final UUID boardVenueId) {
    try {
      TenantContext.setCurrentTenant(tenantKey);
      service.removeVenue(id, boardVenueId, callerId(jwt), true);
      return ResponseEntity.noContent().build();
    } finally {
      TenantContext.clear();
    }
  }

  // ─── Catalog projections (read-only) ──────────────────────────────────────

  @GetMapping("/{id}/catalog")
  @Operation(summary = "Project the catalog data of every venue on a tenant board (platform admin)",
             description = "Live, read-only projection of the board's venues onto their catalog "
                           + "records, ordered by board position. Opt in to catalog sections with "
                           + "`include` (comma-separated: assets, notes, text, master; default all).")
  @ApiResponses({
      @ApiResponse(responseCode = "200", description = "Board catalog projection",
                   content = @Content(schema = @Schema(implementation = BoardDtos.BoardCatalogProjection.class))),
      @ApiResponse(responseCode = "401", description = "Missing or invalid JWT", content = @Content),
      @ApiResponse(responseCode = "403", description = "Access denied — PLATFORM_ADMIN authority required", content = @Content),
      @ApiResponse(responseCode = "404", description = "Board not found", content = @Content)
  })
  public ResponseEntity<BoardDtos.BoardCatalogProjection> projectBoardCatalog(
      @Parameter(description = "8-char tenant key") @PathVariable final String tenantKey,
      @Parameter(description = "Board UUID") @PathVariable final UUID id,
      @RequestParam(required = false) final String include) {
    try {
      TenantContext.setCurrentTenant(tenantKey);
      return ResponseEntity.ok(service.projectBoardCatalog(id, include));
    } finally {
      TenantContext.clear();
    }
  }

  @GetMapping("/{id}/venues/{boardVenueId}/catalog")
  @Operation(summary = "Project one board venue onto its catalog records (platform admin)",
             description = "Live, read-only projection of a single board venue onto its catalog "
                           + "venue and, opt-in, that venue's children and master reference. "
                           + "Use `include` (comma-separated: assets, notes, text, master; default all).")
  @ApiResponses({
      @ApiResponse(responseCode = "200", description = "Board venue catalog projection",
                   content = @Content(schema = @Schema(implementation = BoardDtos.CatalogVenueProjection.class))),
      @ApiResponse(responseCode = "401", description = "Missing or invalid JWT", content = @Content),
      @ApiResponse(responseCode = "403", description = "Access denied — PLATFORM_ADMIN authority required", content = @Content),
      @ApiResponse(responseCode = "404", description = "Board or board venue not found", content = @Content)
  })
  public ResponseEntity<BoardDtos.CatalogVenueProjection> projectVenueCatalog(
      @Parameter(description = "8-char tenant key") @PathVariable final String tenantKey,
      @Parameter(description = "Board UUID") @PathVariable final UUID id,
      @Parameter(description = "Board venue UUID") @PathVariable final UUID boardVenueId,
      @RequestParam(required = false) final String include) {
    try {
      TenantContext.setCurrentTenant(tenantKey);
      return ResponseEntity.ok(service.projectVenueCatalog(id, boardVenueId, include));
    } finally {
      TenantContext.clear();
    }
  }

  private static UUID callerId(final Jwt jwt) {
    return UUID.fromString(jwt.getClaimAsString(JwtClaimNames.USER_ID));
  }
}