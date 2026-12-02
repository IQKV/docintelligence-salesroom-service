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

package com.iqkv.docintelligence.salesroomservice.comment;

import jakarta.validation.Valid;
import java.util.List;
import java.util.UUID;

import com.iqkv.docintelligence.salesroomservice.comment.dto.CommentDtos;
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
 * Tenant-facing REST surface for comments
 * ({@code /api/v1/salesroom/boards/{boardId}/comments}).
 *
 * <p>Listing is open to any tenant member; internal comments are only returned to
 * privileged callers ({@code includeInternal=true} + TENANT_OWNER/ADMIN). Posting requires
 * board ownership. Body updates and deletes are limited to the comment's author, with an
 * owner/admin override. The comment author is always the JWT caller — the author side is
 * never taken from the request body.
 */
@RestController
@RequestMapping("/api/v1/salesroom/boards/{boardId}/comments")
@Tag(name = "Salesroom Comments", description = "Two-sided Q&A and notes on a salesroom board")
@SecurityRequirement(name = "bearerAuth")
public class CommentRestResource {

  private final CommentService service;

  public CommentRestResource(final CommentService service) {
    this.service = service;
  }

  @GetMapping
  @PreAuthorize("hasAnyAuthority('MEMBER', 'TENANT_OWNER', 'ADMIN')")
  @Operation(summary = "List comments on a board",
             description = "Optionally filtered to one venue via the boardVenueId query parameter. "
                           + "Internal (planner-only) comments are returned only to privileged "
                           + "callers passing includeInternal=true.")
  @Parameter(name = "X-Tenant-ID", in = ParameterIn.HEADER, required = false)
  @ApiResponses({
      @ApiResponse(responseCode = "200", description = "Comment list",
                   content = @Content(schema = @Schema(implementation = CommentDtos.CommentListResponse.class))),
      @ApiResponse(responseCode = "401", description = "Missing or invalid JWT", content = @Content),
      @ApiResponse(responseCode = "403", description = "Access denied", content = @Content),
      @ApiResponse(responseCode = "404", description = "Board not found", content = @Content)
  })
  public ResponseEntity<CommentDtos.CommentListResponse> list(
      @Parameter(description = "Board UUID") @PathVariable final UUID boardId,
      @AuthenticationPrincipal final Jwt jwt,
      @Parameter(description = "Optional board-venue UUID to scope the thread")
      @RequestParam(required = false) final UUID boardVenueId,
      @RequestParam(defaultValue = "false") final boolean includeInternal) {
    // Only privileged callers may see internal comments.
    final boolean allowed = includeInternal && isPrivileged(jwt);
    return ResponseEntity.ok(service.listByBoard(boardId, boardVenueId, allowed));
  }

  @GetMapping("/count")
  @PreAuthorize("hasAnyAuthority('MEMBER', 'TENANT_OWNER', 'ADMIN')")
  @Operation(summary = "Count comments on a board",
             description = "Optionally scoped to a board venue. Internal comments are counted "
                           + "only for tenant owners and admins when includeInternal=true.")
  @Parameter(name = "X-Tenant-ID", in = ParameterIn.HEADER, required = false)
  @ApiResponses({
      @ApiResponse(responseCode = "200", description = "Comment count",
                   content = @Content(schema = @Schema(implementation = CommentDtos.CommentCountResponse.class))),
      @ApiResponse(responseCode = "401", description = "Missing or invalid JWT", content = @Content),
      @ApiResponse(responseCode = "403", description = "Access denied", content = @Content),
      @ApiResponse(responseCode = "404", description = "Board or board venue not found", content = @Content)
  })
  public ResponseEntity<CommentDtos.CommentCountResponse> count(
      @Parameter(description = "Board UUID") @PathVariable final UUID boardId,
      @AuthenticationPrincipal final Jwt jwt,
      @Parameter(description = "Optional board-venue UUID to scope the count")
      @RequestParam(required = false) final UUID boardVenueId,
      @RequestParam(defaultValue = "false") final boolean includeInternal) {
    final boolean allowed = includeInternal && isPrivileged(jwt);
    return ResponseEntity.ok(service.countByBoard(boardId, boardVenueId, allowed));
  }

  @PostMapping
  @PreAuthorize("hasAnyAuthority('MEMBER', 'TENANT_OWNER', 'ADMIN')")
  @Operation(summary = "Post a comment (board creator or owner/admin only)",
             description = "The author is recorded from the JWT — the author side never comes "
                           + "from the request body. boardVenueId optionally scopes the comment "
                           + "to one venue of the board; internal=true marks it planner-only.")
  @Parameter(name = "X-Tenant-ID", in = ParameterIn.HEADER, required = false)
  @ApiResponses({
      @ApiResponse(responseCode = "201", description = "Comment posted",
                   content = @Content(schema = @Schema(implementation = CommentDtos.CommentResponse.class))),
      @ApiResponse(responseCode = "400", description = "Validation failed", content = @Content),
      @ApiResponse(responseCode = "401", description = "Missing or invalid JWT", content = @Content),
      @ApiResponse(responseCode = "403", description = "Access denied — not the board creator", content = @Content),
      @ApiResponse(responseCode = "404", description = "Board or board venue not found", content = @Content)
  })
  public ResponseEntity<CommentDtos.CommentResponse> create(
      @AuthenticationPrincipal final Jwt jwt,
      @PathVariable final UUID boardId,
      @Valid @RequestBody final CommentDtos.CommentCreateRequest request) {
    return ResponseEntity.status(HttpStatus.CREATED)
        .body(service.create(boardId, request, callerId(jwt), canEditAny(jwt)));
  }

  @PatchMapping("/{id}/body")
  @PreAuthorize("hasAnyAuthority('MEMBER', 'TENANT_OWNER', 'ADMIN')")
  @Operation(summary = "Update the body of a comment (author or owner/admin only)")
  @Parameter(name = "X-Tenant-ID", in = ParameterIn.HEADER, required = false)
  @ApiResponses({
      @ApiResponse(responseCode = "200", description = "Comment updated",
                   content = @Content(schema = @Schema(implementation = CommentDtos.CommentResponse.class))),
      @ApiResponse(responseCode = "401", description = "Missing or invalid JWT", content = @Content),
      @ApiResponse(responseCode = "403", description = "Access denied — not the comment author", content = @Content),
      @ApiResponse(responseCode = "404", description = "Comment not found in this board", content = @Content)
  })
  public ResponseEntity<CommentDtos.CommentResponse> updateBody(
      @AuthenticationPrincipal final Jwt jwt,
      @PathVariable final UUID boardId,
      @Parameter(description = "Comment UUID") @PathVariable final UUID id,
      @Valid @RequestBody final CommentDtos.CommentUpdateBodyRequest request) {
    return ResponseEntity.ok(
        service.updateBody(boardId, id, request, callerId(jwt), canEditAny(jwt)));
  }

  @DeleteMapping("/{id}")
  @PreAuthorize("hasAnyAuthority('TENANT_OWNER', 'ADMIN')")
  @Operation(summary = "Delete a comment (author or owner/admin only)")
  @Parameter(name = "X-Tenant-ID", in = ParameterIn.HEADER, required = false)
  @ApiResponses({
      @ApiResponse(responseCode = "204", description = "Comment deleted", content = @Content),
      @ApiResponse(responseCode = "401", description = "Missing or invalid JWT", content = @Content),
      @ApiResponse(responseCode = "403", description = "Access denied — not the comment author", content = @Content),
      @ApiResponse(responseCode = "404", description = "Comment not found in this board", content = @Content)
  })
  public ResponseEntity<Void> delete(
      @AuthenticationPrincipal final Jwt jwt,
      @PathVariable final UUID boardId,
      @Parameter(description = "Comment UUID") @PathVariable final UUID id) {
    service.delete(boardId, id, callerId(jwt), canEditAny(jwt));
    return ResponseEntity.noContent().build();
  }

  private static UUID callerId(final Jwt jwt) {
    return UUID.fromString(jwt.getClaimAsString(JwtClaimNames.USER_ID));
  }

  /** Tenant owners and admins may act on any comment and see internal ones. */
  private static boolean canEditAny(final Jwt jwt) {
    final List<String> authorities = jwt.getClaimAsStringList(JwtClaimNames.AUTHORITIES);
    return authorities != null
        && (authorities.contains("TENANT_OWNER") || authorities.contains("ADMIN"));
  }

  private static boolean isPrivileged(final Jwt jwt) {
    return canEditAny(jwt);
  }
}
