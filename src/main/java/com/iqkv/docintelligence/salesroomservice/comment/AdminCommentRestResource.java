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
import java.util.UUID;

import com.iqkv.docintelligence.salesroomservice.comment.dto.CommentDtos;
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
 * Platform-admin CRUD over a tenant board's comments
 * ({@code /api/v1/salesroom/admin/{tenantKey}/boards/{boardId}/comments}).
 *
 * <p>Requests are scoped to the tenant named in {@code {tenantKey}}: the controller sets
 * {@code TenantContext} so queries route to {@code t_{tenantKey}}. The path is under
 * {@code /admin/}, so {@code TenantExtractionFilter} does not run and {@code SecurityConfig}
 * enforces {@code PLATFORM_ADMIN}. Internal comments are always included, and mutations
 * bypass the creator-ownership check.
 */
@RestController
@RequestMapping("/api/v1/salesroom/admin/{tenantKey}/boards/{boardId}/comments")
@Tag(name = "Admin Salesroom Comments", description = "Platform-admin CRUD over tenant board comments")
@SecurityRequirement(name = "bearerAuth")
@PreAuthorize("hasAuthority('PLATFORM_ADMIN')")
public class AdminCommentRestResource {

  private final CommentService service;

  public AdminCommentRestResource(final CommentService service) {
    this.service = service;
  }

  @GetMapping
  @Operation(summary = "List comments on a tenant board (platform admin, includes internal)")
  @ApiResponses({
      @ApiResponse(responseCode = "200", description = "Comment list",
                   content = @Content(schema = @Schema(implementation = CommentDtos.CommentListResponse.class))),
      @ApiResponse(responseCode = "401", description = "Missing or invalid JWT", content = @Content),
      @ApiResponse(responseCode = "403", description = "Access denied — PLATFORM_ADMIN authority required", content = @Content),
      @ApiResponse(responseCode = "404", description = "Board not found", content = @Content)
  })
  public ResponseEntity<CommentDtos.CommentListResponse> list(
      @Parameter(description = "8-char tenant key") @PathVariable final String tenantKey,
      @Parameter(description = "Board UUID") @PathVariable final UUID boardId,
      @Parameter(description = "Optional board-venue UUID to scope the thread")
      @RequestParam(required = false) final UUID boardVenueId) {
    try {
      TenantContext.setCurrentTenant(tenantKey);
      return ResponseEntity.ok(service.listByBoard(boardId, boardVenueId, true));
    } finally {
      TenantContext.clear();
    }
  }

  @GetMapping("/count")
  @Operation(summary = "Count comments on a tenant board (platform admin, includes internal)")
  @ApiResponses({
      @ApiResponse(responseCode = "200", description = "Comment count",
                   content = @Content(schema = @Schema(implementation = CommentDtos.CommentCountResponse.class))),
      @ApiResponse(responseCode = "401", description = "Missing or invalid JWT", content = @Content),
      @ApiResponse(responseCode = "403", description = "Access denied — PLATFORM_ADMIN authority required", content = @Content),
      @ApiResponse(responseCode = "404", description = "Board or board venue not found", content = @Content)
  })
  public ResponseEntity<CommentDtos.CommentCountResponse> count(
      @Parameter(description = "8-char tenant key") @PathVariable final String tenantKey,
      @Parameter(description = "Board UUID") @PathVariable final UUID boardId,
      @Parameter(description = "Optional board-venue UUID to scope the count")
      @RequestParam(required = false) final UUID boardVenueId) {
    try {
      TenantContext.setCurrentTenant(tenantKey);
      return ResponseEntity.ok(service.countByBoard(boardId, boardVenueId, true));
    } finally {
      TenantContext.clear();
    }
  }

  @PostMapping
  @Operation(summary = "Post a comment to a tenant board (platform admin)")
  @ApiResponses({
      @ApiResponse(responseCode = "201", description = "Comment posted",
                   content = @Content(schema = @Schema(implementation = CommentDtos.CommentResponse.class))),
      @ApiResponse(responseCode = "400", description = "Validation failed", content = @Content),
      @ApiResponse(responseCode = "401", description = "Missing or invalid JWT", content = @Content),
      @ApiResponse(responseCode = "403", description = "Access denied — PLATFORM_ADMIN authority required", content = @Content),
      @ApiResponse(responseCode = "404", description = "Board or board venue not found", content = @Content)
  })
  public ResponseEntity<CommentDtos.CommentResponse> create(
      @Parameter(description = "8-char tenant key") @PathVariable final String tenantKey,
      @AuthenticationPrincipal final Jwt jwt,
      @Parameter(description = "Board UUID") @PathVariable final UUID boardId,
      @Valid @RequestBody final CommentDtos.CommentCreateRequest request) {
    try {
      TenantContext.setCurrentTenant(tenantKey);
      return ResponseEntity.status(HttpStatus.CREATED)
          .body(service.create(boardId, request, callerId(jwt), true));
    } finally {
      TenantContext.clear();
    }
  }

  @PatchMapping("/{id}/body")
  @Operation(summary = "Update the body of a tenant board comment (platform admin)")
  @ApiResponses({
      @ApiResponse(responseCode = "200", description = "Comment updated",
                   content = @Content(schema = @Schema(implementation = CommentDtos.CommentResponse.class))),
      @ApiResponse(responseCode = "401", description = "Missing or invalid JWT", content = @Content),
      @ApiResponse(responseCode = "403", description = "Access denied — PLATFORM_ADMIN authority required", content = @Content),
      @ApiResponse(responseCode = "404", description = "Comment not found in this board", content = @Content)
  })
  public ResponseEntity<CommentDtos.CommentResponse> updateBody(
      @Parameter(description = "8-char tenant key") @PathVariable final String tenantKey,
      @AuthenticationPrincipal final Jwt jwt,
      @Parameter(description = "Board UUID") @PathVariable final UUID boardId,
      @Parameter(description = "Comment UUID") @PathVariable final UUID id,
      @Valid @RequestBody final CommentDtos.CommentUpdateBodyRequest request) {
    try {
      TenantContext.setCurrentTenant(tenantKey);
      return ResponseEntity.ok(service.updateBody(boardId, id, request, callerId(jwt), true));
    } finally {
      TenantContext.clear();
    }
  }

  @DeleteMapping("/{id}")
  @Operation(summary = "Delete a tenant board comment (platform admin)")
  @ApiResponses({
      @ApiResponse(responseCode = "204", description = "Comment deleted", content = @Content),
      @ApiResponse(responseCode = "401", description = "Missing or invalid JWT", content = @Content),
      @ApiResponse(responseCode = "403", description = "Access denied — PLATFORM_ADMIN authority required", content = @Content),
      @ApiResponse(responseCode = "404", description = "Comment not found in this board", content = @Content)
  })
  public ResponseEntity<Void> delete(
      @Parameter(description = "8-char tenant key") @PathVariable final String tenantKey,
      @AuthenticationPrincipal final Jwt jwt,
      @Parameter(description = "Board UUID") @PathVariable final UUID boardId,
      @Parameter(description = "Comment UUID") @PathVariable final UUID id) {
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
