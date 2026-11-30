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
 * <p>All endpoints require a valid JWT and a resolved tenant context.
 * The {@code createdBy} value is always read from the JWT {@code user_id} claim.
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
  @Operation(summary = "List boards for the calling planner")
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
      @RequestParam(defaultValue = "20") final int limit,
      @RequestParam(defaultValue = "0") final int offset) {
    final UUID callerId = callerId(jwt);
    return ResponseEntity.ok(service.listByPlanner(callerId, status, limit, offset));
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
    return ResponseEntity.status(HttpStatus.CREATED).body(service.create(request, callerId(jwt)));
  }

  @PatchMapping("/{id}")
  @PreAuthorize("hasAnyAuthority('MEMBER', 'TENANT_OWNER', 'ADMIN')")
  @Operation(summary = "Partially update a board")
  @Parameter(name = "X-Tenant-ID", in = ParameterIn.HEADER, required = false,
             description = "8-char alphanumeric tenant key.")
  @ApiResponses({
      @ApiResponse(responseCode = "200", description = "Board updated",
                   content = @Content(schema = @Schema(implementation = BoardDtos.BoardResponse.class))),
      @ApiResponse(responseCode = "401", description = "Missing or invalid JWT", content = @Content),
      @ApiResponse(responseCode = "403", description = "Access denied", content = @Content),
      @ApiResponse(responseCode = "404", description = "Board not found", content = @Content)
  })
  public ResponseEntity<BoardDtos.BoardResponse> patch(
      @Parameter(description = "Board UUID") @PathVariable final UUID id,
      @RequestBody final BoardDtos.BoardPatchRequest request) {
    return ResponseEntity.ok(service.patch(id, request));
  }

  @DeleteMapping("/{id}")
  @PreAuthorize("hasAnyAuthority('TENANT_OWNER', 'ADMIN')")
  @Operation(summary = "Delete a board")
  @Parameter(name = "X-Tenant-ID", in = ParameterIn.HEADER, required = false,
             description = "8-char alphanumeric tenant key.")
  @ApiResponses({
      @ApiResponse(responseCode = "204", description = "Board deleted", content = @Content),
      @ApiResponse(responseCode = "401", description = "Missing or invalid JWT", content = @Content),
      @ApiResponse(responseCode = "403", description = "Access denied — TENANT_OWNER or ADMIN required", content = @Content),
      @ApiResponse(responseCode = "404", description = "Board not found", content = @Content)
  })
  public ResponseEntity<Void> delete(
      @Parameter(description = "Board UUID") @PathVariable final UUID id) {
    service.delete(id);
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

  @PostMapping("/{boardId}/venues")
  @PreAuthorize("hasAnyAuthority('MEMBER', 'TENANT_OWNER', 'ADMIN')")
  @Operation(summary = "Add a venue to a board")
  @Parameter(name = "X-Tenant-ID", in = ParameterIn.HEADER, required = false,
             description = "8-char alphanumeric tenant key.")
  @ApiResponses({
      @ApiResponse(responseCode = "201", description = "Venue added",
                   content = @Content(schema = @Schema(implementation = BoardDtos.BoardVenueResponse.class))),
      @ApiResponse(responseCode = "400", description = "Validation failed or duplicate venue", content = @Content),
      @ApiResponse(responseCode = "401", description = "Missing or invalid JWT", content = @Content),
      @ApiResponse(responseCode = "403", description = "Access denied", content = @Content),
      @ApiResponse(responseCode = "404", description = "Board not found", content = @Content)
  })
  public ResponseEntity<BoardDtos.BoardVenueResponse> addVenue(
      @Parameter(description = "Board UUID") @PathVariable final UUID boardId,
      @Valid @RequestBody final BoardDtos.BoardVenueAddRequest request) {
    return ResponseEntity.status(HttpStatus.CREATED).body(service.addVenue(boardId, request));
  }

  @PatchMapping("/{boardId}/venues/{boardVenueId}")
  @PreAuthorize("hasAnyAuthority('MEMBER', 'TENANT_OWNER', 'ADMIN')")
  @Operation(summary = "Partially update a board venue")
  @Parameter(name = "X-Tenant-ID", in = ParameterIn.HEADER, required = false,
             description = "8-char alphanumeric tenant key.")
  @ApiResponses({
      @ApiResponse(responseCode = "200", description = "Venue updated",
                   content = @Content(schema = @Schema(implementation = BoardDtos.BoardVenueResponse.class))),
      @ApiResponse(responseCode = "401", description = "Missing or invalid JWT", content = @Content),
      @ApiResponse(responseCode = "403", description = "Access denied", content = @Content),
      @ApiResponse(responseCode = "404", description = "Board venue not found", content = @Content)
  })
  public ResponseEntity<BoardDtos.BoardVenueResponse> patchVenue(
      @Parameter(description = "Board UUID") @PathVariable final UUID boardId,
      @Parameter(description = "Board venue UUID") @PathVariable final UUID boardVenueId,
      @RequestBody final BoardDtos.BoardVenuePatchRequest request) {
    return ResponseEntity.ok(service.patchVenue(boardVenueId, request));
  }

  @DeleteMapping("/{boardId}/venues/{boardVenueId}")
  @PreAuthorize("hasAnyAuthority('MEMBER', 'TENANT_OWNER', 'ADMIN')")
  @Operation(summary = "Remove a venue from a board")
  @Parameter(name = "X-Tenant-ID", in = ParameterIn.HEADER, required = false,
             description = "8-char alphanumeric tenant key.")
  @ApiResponses({
      @ApiResponse(responseCode = "204", description = "Venue removed", content = @Content),
      @ApiResponse(responseCode = "401", description = "Missing or invalid JWT", content = @Content),
      @ApiResponse(responseCode = "403", description = "Access denied", content = @Content),
      @ApiResponse(responseCode = "404", description = "Board venue not found", content = @Content)
  })
  public ResponseEntity<Void> removeVenue(
      @Parameter(description = "Board UUID") @PathVariable final UUID boardId,
      @Parameter(description = "Board venue UUID") @PathVariable final UUID boardVenueId) {
    service.removeVenue(boardVenueId);
    return ResponseEntity.noContent().build();
  }

  private static UUID callerId(final Jwt jwt) {
    return UUID.fromString(jwt.getClaimAsString(JwtClaimNames.USER_ID));
  }
}
