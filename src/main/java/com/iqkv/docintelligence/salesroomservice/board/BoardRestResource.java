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
import java.util.List;
import java.util.UUID;

import com.iqkv.docintelligence.salesroomservice.board.dto.BoardDtos;
import com.iqkv.docintelligence.salesroomservice.infrastructure.security.JwtClaimNames;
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
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

/**
 * Tenant-facing REST surface for salesroom boards
 * ({@code /api/v1/salesroom/boards}).
 *
 * <p>Reads are open to any tenant member. Mutations require the caller to be the board's
 * creator; TENANT_OWNER and ADMIN callers may mutate any board. The actor identity is
 * always read from the JWT {@code user_id} claim, never from the request body.
 */
@RestController
@RequestMapping("/api/v1/salesroom/boards")
@Tag(name = "Salesroom Boards", description = "Salesroom board management for planners")
@SecurityRequirement(name = "bearerAuth")
public class BoardRestResource {

  private final BoardService service;

  public BoardRestResource(final BoardService service) {
    this.service = service;
  }

  // ─── Boards ───────────────────────────────────────────────────────────────

  @GetMapping
  @PreAuthorize("hasAnyAuthority('MEMBER', 'TENANT_OWNER', 'ADMIN')")
  @Operation(summary = "List boards for the calling planner",
             description = "Returns the calling planner's boards, most recently updated first. "
                           + "Pass `venueId` to instead list every board in the tenant that "
                           + "features that catalog venue, independent of creator. "
                           + "`status` optionally narrows either mode.")
  @Parameter(name = "X-Tenant-ID", in = ParameterIn.HEADER, required = false,
             description = "8-char alphanumeric tenant key.")
  @ApiResponses({
      @ApiResponse(responseCode = "200", description = "Board list",
                   content = @Content(schema = @Schema(implementation = BoardDtos.BoardListResponse.class))),
      @ApiResponse(responseCode = "401", description = "Missing or invalid JWT", content = @Content),
      @ApiResponse(responseCode = "403", description = "Access denied", content = @Content)
  })
  public ResponseEntity<BoardDtos.BoardListResponse> list(
      @AuthenticationPrincipal final Jwt jwt,
      @RequestParam(required = false) final String status,
      @Parameter(description = "Catalog venue UUID — lists the tenant boards that feature it")
      @RequestParam(required = false) final UUID venueId,
      @RequestParam(defaultValue = "20") final int limit,
      @RequestParam(defaultValue = "0") final int offset) {
    if (venueId != null) {
      return ResponseEntity.ok(service.listByVenue(venueId, status, limit, offset));
    }
    return ResponseEntity.ok(service.listByPlanner(callerId(jwt), status, limit, offset));
  }

  @GetMapping("/count")
  @PreAuthorize("hasAnyAuthority('MEMBER', 'TENANT_OWNER', 'ADMIN')")
  @Operation(summary = "Count boards in the current tenant",
             description = "Counts all boards in the resolved tenant schema, independent of creator. "
                           + "Optionally filters by status.")
  @Parameter(name = "X-Tenant-ID", in = ParameterIn.HEADER, required = false,
             description = "8-char alphanumeric tenant key.")
  @ApiResponses({
      @ApiResponse(responseCode = "200", description = "Board count",
                   content = @Content(schema = @Schema(implementation = BoardDtos.BoardCountResponse.class))),
      @ApiResponse(responseCode = "401", description = "Missing or invalid JWT", content = @Content),
      @ApiResponse(responseCode = "403", description = "Access denied", content = @Content)
  })
  public ResponseEntity<BoardDtos.BoardCountResponse> count(
      @RequestParam(required = false) final String status) {
    return ResponseEntity.ok(service.countByTenant(status));
  }

  @GetMapping("/{id}")
  @PreAuthorize("hasAnyAuthority('MEMBER', 'TENANT_OWNER', 'ADMIN')")
  @Operation(summary = "Get a board by id")
  @Parameter(name = "X-Tenant-ID", in = ParameterIn.HEADER, required = false,
             description = "8-char alphanumeric tenant key.")
  @ApiResponses({
      @ApiResponse(responseCode = "200", description = "Board found",
                   content = @Content(schema = @Schema(implementation = BoardDtos.BoardResponse.class))),
      @ApiResponse(responseCode = "401", description = "Missing or invalid JWT", content = @Content),
      @ApiResponse(responseCode = "403", description = "Access denied", content = @Content),
      @ApiResponse(responseCode = "404", description = "Board not found", content = @Content)
  })
  public ResponseEntity<BoardDtos.BoardResponse> getById(
      @Parameter(description = "Board UUID") @PathVariable final UUID id) {
    return ResponseEntity.ok(service.getById(id));
  }

  @PostMapping
  @PreAuthorize("hasAnyAuthority('MEMBER', 'TENANT_OWNER', 'ADMIN')")
  @Operation(summary = "Create a board")
  @Parameter(name = "X-Tenant-ID", in = ParameterIn.HEADER, required = false,
             description = "8-char alphanumeric tenant key.")
  @ApiResponses({
      @ApiResponse(responseCode = "201", description = "Board created",
                   content = @Content(schema = @Schema(implementation = BoardDtos.BoardResponse.class))),
      @ApiResponse(responseCode = "400", description = "Validation failed", content = @Content),
      @ApiResponse(responseCode = "401", description = "Missing or invalid JWT", content = @Content),
      @ApiResponse(responseCode = "403", description = "Access denied", content = @Content)
  })
  public ResponseEntity<BoardDtos.BoardResponse> create(
      @AuthenticationPrincipal final Jwt jwt,
      @Valid @RequestBody final BoardDtos.BoardCreateRequest request) {
    final String planCode = jwt.getClaimAsString(JwtClaimNames.PLAN_CODE);
    return ResponseEntity.status(HttpStatus.CREATED)
        .body(service.create(request, callerId(jwt), planCode));
  }

  @PatchMapping("/{id}")
  @PreAuthorize("hasAnyAuthority('MEMBER', 'TENANT_OWNER', 'ADMIN')")
  @Operation(summary = "Partially update a board (creator or owner/admin only)",
             description = "Only the board creator may patch a board; TENANT_OWNER and ADMIN "
                           + "callers may patch any board. Rejected with 400 when the board "
                           + "is APPROVED or ARCHIVED — an approved board is frozen.")
  @Parameter(name = "X-Tenant-ID", in = ParameterIn.HEADER, required = false,
             description = "8-char alphanumeric tenant key.")
  @ApiResponses({
      @ApiResponse(responseCode = "200", description = "Board updated",
                   content = @Content(schema = @Schema(implementation = BoardDtos.BoardResponse.class))),
      @ApiResponse(responseCode = "400", description = "Board is APPROVED or ARCHIVED", content = @Content),
      @ApiResponse(responseCode = "401", description = "Missing or invalid JWT", content = @Content),
      @ApiResponse(responseCode = "403", description = "Access denied — not the board creator", content = @Content),
      @ApiResponse(responseCode = "404", description = "Board not found", content = @Content)
  })
  public ResponseEntity<BoardDtos.BoardResponse> patch(
      @AuthenticationPrincipal final Jwt jwt,
      @Parameter(description = "Board UUID") @PathVariable final UUID id,
      @RequestBody final BoardDtos.BoardPatchRequest request) {
    return ResponseEntity.ok(service.patch(id, request, callerId(jwt), canEditAny(jwt)));
  }

  @DeleteMapping("/{id}")
  @PreAuthorize("hasAnyAuthority('TENANT_OWNER', 'ADMIN')")
  @Operation(summary = "Delete a board (creator or owner/admin only)",
             description = "Only the board creator may delete a board; TENANT_OWNER and ADMIN "
                           + "callers may delete any board. Removes the board's venues too.")
  @Parameter(name = "X-Tenant-ID", in = ParameterIn.HEADER, required = false,
             description = "8-char alphanumeric tenant key.")
  @ApiResponses({
      @ApiResponse(responseCode = "204", description = "Board deleted", content = @Content),
      @ApiResponse(responseCode = "401", description = "Missing or invalid JWT", content = @Content),
      @ApiResponse(responseCode = "403", description = "Access denied — not the board creator", content = @Content),
      @ApiResponse(responseCode = "404", description = "Board not found", content = @Content)
  })
  public ResponseEntity<Void> delete(
      @AuthenticationPrincipal final Jwt jwt,
      @Parameter(description = "Board UUID") @PathVariable final UUID id) {
    service.delete(id, callerId(jwt), canEditAny(jwt));
    return ResponseEntity.noContent().build();
  }

  // ─── Board venues ─────────────────────────────────────────────────────────

  @GetMapping("/{boardId}/venues")
  @PreAuthorize("hasAnyAuthority('MEMBER', 'TENANT_OWNER', 'ADMIN')")
  @Operation(summary = "List venues on a board")
  @Parameter(name = "X-Tenant-ID", in = ParameterIn.HEADER, required = false,
             description = "8-char alphanumeric tenant key.")
  @ApiResponses({
      @ApiResponse(responseCode = "200", description = "Venue list",
                   content = @Content(schema = @Schema(implementation = BoardDtos.BoardVenueListResponse.class))),
      @ApiResponse(responseCode = "401", description = "Missing or invalid JWT", content = @Content),
      @ApiResponse(responseCode = "403", description = "Access denied", content = @Content),
      @ApiResponse(responseCode = "404", description = "Board not found", content = @Content)
  })
  public ResponseEntity<BoardDtos.BoardVenueListResponse> listVenues(
      @Parameter(description = "Board UUID") @PathVariable final UUID boardId) {
    return ResponseEntity.ok(service.listVenues(boardId));
  }

  @GetMapping("/{boardId}/venues/count")
  @PreAuthorize("hasAnyAuthority('MEMBER', 'TENANT_OWNER', 'ADMIN')")
  @Operation(summary = "Count venues on a board")
  @Parameter(name = "X-Tenant-ID", in = ParameterIn.HEADER, required = false,
             description = "8-char alphanumeric tenant key.")
  @ApiResponses({
      @ApiResponse(responseCode = "200", description = "Board venue count",
                   content = @Content(schema = @Schema(implementation = BoardDtos.BoardVenueCountResponse.class))),
      @ApiResponse(responseCode = "401", description = "Missing or invalid JWT", content = @Content),
      @ApiResponse(responseCode = "403", description = "Access denied", content = @Content),
      @ApiResponse(responseCode = "404", description = "Board not found", content = @Content)
  })
  public ResponseEntity<BoardDtos.BoardVenueCountResponse> countVenues(
      @Parameter(description = "Board UUID") @PathVariable final UUID boardId) {
    return ResponseEntity.ok(service.countVenues(boardId));
  }

  @PostMapping("/{boardId}/venues")
  @PreAuthorize("hasAnyAuthority('MEMBER', 'TENANT_OWNER', 'ADMIN')")
  @Operation(summary = "Add a venue to a board (creator or owner/admin only)")
  @Parameter(name = "X-Tenant-ID", in = ParameterIn.HEADER, required = false,
             description = "8-char alphanumeric tenant key.")
  @ApiResponses({
      @ApiResponse(responseCode = "201", description = "Venue added",
                   content = @Content(schema = @Schema(implementation = BoardDtos.BoardVenueResponse.class))),
      @ApiResponse(responseCode = "400", description = "Duplicate venue or board is APPROVED/ARCHIVED", content = @Content),
      @ApiResponse(responseCode = "401", description = "Missing or invalid JWT", content = @Content),
      @ApiResponse(responseCode = "403", description = "Access denied — not the board creator", content = @Content),
      @ApiResponse(responseCode = "404", description = "Board not found", content = @Content)
  })
  public ResponseEntity<BoardDtos.BoardVenueResponse> addVenue(
      @AuthenticationPrincipal final Jwt jwt,
      @Parameter(description = "Board UUID") @PathVariable final UUID boardId,
      @Valid @RequestBody final BoardDtos.BoardVenueAddRequest request) {
    return ResponseEntity.status(HttpStatus.CREATED)
        .body(service.addVenue(boardId, request, callerId(jwt), canEditAny(jwt)));
  }

  @PatchMapping("/{boardId}/venues/{boardVenueId}")
  @PreAuthorize("hasAnyAuthority('MEMBER', 'TENANT_OWNER', 'ADMIN')")
  @Operation(summary = "Partially update a board venue (creator or owner/admin only)",
             description = "The venue must belong to the given board. Only the board creator "
                           + "may edit it; TENANT_OWNER and ADMIN may edit any board's venue.")
  @Parameter(name = "X-Tenant-ID", in = ParameterIn.HEADER, required = false,
             description = "8-char alphanumeric tenant key.")
  @ApiResponses({
      @ApiResponse(responseCode = "200", description = "Venue updated",
                   content = @Content(schema = @Schema(implementation = BoardDtos.BoardVenueResponse.class))),
      @ApiResponse(responseCode = "400", description = "Board is APPROVED or ARCHIVED", content = @Content),
      @ApiResponse(responseCode = "401", description = "Missing or invalid JWT", content = @Content),
      @ApiResponse(responseCode = "403", description = "Access denied — not the board creator", content = @Content),
      @ApiResponse(responseCode = "404", description = "Board or board venue not found", content = @Content)
  })
  public ResponseEntity<BoardDtos.BoardVenueResponse> patchVenue(
      @AuthenticationPrincipal final Jwt jwt,
      @Parameter(description = "Board UUID") @PathVariable final UUID boardId,
      @Parameter(description = "Board venue UUID") @PathVariable final UUID boardVenueId,
      @RequestBody final BoardDtos.BoardVenuePatchRequest request) {
    return ResponseEntity.ok(
        service.patchVenue(boardId, boardVenueId, request, callerId(jwt), canEditAny(jwt)));
  }

  @DeleteMapping("/{boardId}/venues/{boardVenueId}")
  @PreAuthorize("hasAnyAuthority('MEMBER', 'TENANT_OWNER', 'ADMIN')")
  @Operation(summary = "Remove a venue from a board (creator or owner/admin only)")
  @Parameter(name = "X-Tenant-ID", in = ParameterIn.HEADER, required = false,
             description = "8-char alphanumeric tenant key.")
  @ApiResponses({
      @ApiResponse(responseCode = "204", description = "Venue removed", content = @Content),
      @ApiResponse(responseCode = "401", description = "Missing or invalid JWT", content = @Content),
      @ApiResponse(responseCode = "403", description = "Access denied — not the board creator", content = @Content),
      @ApiResponse(responseCode = "404", description = "Board or board venue not found", content = @Content)
  })
  public ResponseEntity<Void> removeVenue(
      @AuthenticationPrincipal final Jwt jwt,
      @Parameter(description = "Board UUID") @PathVariable final UUID boardId,
      @Parameter(description = "Board venue UUID") @PathVariable final UUID boardVenueId) {
    service.removeVenue(boardId, boardVenueId, callerId(jwt), canEditAny(jwt));
    return ResponseEntity.noContent().build();
  }

  // ─── Catalog projections (read-only) ──────────────────────────────────────

  @GetMapping("/{boardId}/catalog")
  @PreAuthorize("hasAnyAuthority('MEMBER', 'TENANT_OWNER', 'ADMIN')")
  @Operation(summary = "Project the catalog data of every venue on a board",
             description = "Live, read-only projection of the board's venues onto their catalog "
                           + "records, ordered by board position. Opt in to catalog sections with "
                           + "`include` (comma-separated: assets, notes, text, master; default all).")
  @Parameter(name = "X-Tenant-ID", in = ParameterIn.HEADER, required = false,
             description = "8-char alphanumeric tenant key.")
  @ApiResponses({
      @ApiResponse(responseCode = "200", description = "Board catalog projection",
                   content = @Content(schema = @Schema(implementation = BoardDtos.BoardCatalogProjection.class))),
      @ApiResponse(responseCode = "401", description = "Missing or invalid JWT", content = @Content),
      @ApiResponse(responseCode = "403", description = "Access denied", content = @Content),
      @ApiResponse(responseCode = "404", description = "Board not found", content = @Content)
  })
  public ResponseEntity<BoardDtos.BoardCatalogProjection> projectBoardCatalog(
      @Parameter(description = "Board UUID") @PathVariable final UUID boardId,
      @RequestParam(required = false) final String include) {
    return ResponseEntity.ok(service.projectBoardCatalog(boardId, include));
  }

  @GetMapping("/{boardId}/venues/{boardVenueId}/catalog")
  @PreAuthorize("hasAnyAuthority('MEMBER', 'TENANT_OWNER', 'ADMIN')")
  @Operation(summary = "Project one board venue onto its catalog records",
             description = "Live, read-only projection of a single board venue onto its catalog "
                           + "venue and, opt-in, that venue's children and master reference. "
                           + "Use `include` (comma-separated: assets, notes, text, master; default all).")
  @Parameter(name = "X-Tenant-ID", in = ParameterIn.HEADER, required = false,
             description = "8-char alphanumeric tenant key.")
  @ApiResponses({
      @ApiResponse(responseCode = "200", description = "Board venue catalog projection",
                   content = @Content(schema = @Schema(implementation = BoardDtos.CatalogVenueProjection.class))),
      @ApiResponse(responseCode = "401", description = "Missing or invalid JWT", content = @Content),
      @ApiResponse(responseCode = "403", description = "Access denied", content = @Content),
      @ApiResponse(responseCode = "404", description = "Board or board venue not found", content = @Content)
  })
  public ResponseEntity<BoardDtos.CatalogVenueProjection> projectVenueCatalog(
      @Parameter(description = "Board UUID") @PathVariable final UUID boardId,
      @Parameter(description = "Board venue UUID") @PathVariable final UUID boardVenueId,
      @RequestParam(required = false) final String include) {
    return ResponseEntity.ok(service.projectVenueCatalog(boardId, boardVenueId, include));
  }

  private static UUID callerId(final Jwt jwt) {
    return UUID.fromString(jwt.getClaimAsString(JwtClaimNames.USER_ID));
  }

  /** Tenant owners and admins may mutate any board, not just their own. */
  private static boolean canEditAny(final Jwt jwt) {
    final List<String> authorities = jwt.getClaimAsStringList(JwtClaimNames.AUTHORITIES);
    return authorities != null
        && (authorities.contains("TENANT_OWNER") || authorities.contains("ADMIN"));
  }
}
