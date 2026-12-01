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
 * <p>{@code includeInternal} defaults to {@code false}. Planner callers (TENANT_OWNER/ADMIN/MEMBER)
 * may pass {@code includeInternal=true} to see internal notes; the client-facing microsite
 * always omits them.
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
  @Operation(summary = "List board-scoped comments")
  @Parameter(name = "X-Tenant-ID", in = ParameterIn.HEADER, required = false)
  @ApiResponses({
      @ApiResponse(responseCode = "200", description = "Comment list",
                   content = @Content(schema = @Schema(implementation = CommentDtos.CommentListResponse.class))),
      @ApiResponse(responseCode = "401", description = "Missing or invalid JWT", content = @Content),
      @ApiResponse(responseCode = "403", description = "Access denied", content = @Content)
  })
  public ResponseEntity<CommentDtos.CommentListResponse> listByBoard(
      @Parameter(description = "Board UUID") @PathVariable final UUID boardId,
      @AuthenticationPrincipal final Jwt jwt,
      @RequestParam(defaultValue = "false") final boolean includeInternal) {
    // Only privileged callers may see internal comments.
    final boolean allowed = includeInternal && isPrivileged(jwt);
    return ResponseEntity.ok(service.listByBoard(boardId, allowed));
  }

  @PostMapping
  @PreAuthorize("hasAnyAuthority('MEMBER', 'TENANT_OWNER', 'ADMIN')")
  @Operation(summary = "Post a comment")
  @Parameter(name = "X-Tenant-ID", in = ParameterIn.HEADER, required = false)
  @ApiResponses({
      @ApiResponse(responseCode = "201", description = "Comment posted",
                   content = @Content(schema = @Schema(implementation = CommentDtos.CommentResponse.class))),
      @ApiResponse(responseCode = "400", description = "Validation failed", content = @Content),
      @ApiResponse(responseCode = "401", description = "Missing or invalid JWT", content = @Content),
      @ApiResponse(responseCode = "403", description = "Access denied", content = @Content)
  })
  public ResponseEntity<CommentDtos.CommentResponse> create(
      @PathVariable final UUID boardId,
      @Valid @RequestBody final CommentDtos.CommentCreateRequest request) {
    return ResponseEntity.status(HttpStatus.CREATED).body(service.create(request));
  }

  @PatchMapping("/{id}/body")
  @PreAuthorize("hasAnyAuthority('MEMBER', 'TENANT_OWNER', 'ADMIN')")
  @Operation(summary = "Update the body of a comment")
  @Parameter(name = "X-Tenant-ID", in = ParameterIn.HEADER, required = false)
  @ApiResponses({
      @ApiResponse(responseCode = "200", description = "Comment updated",
                   content = @Content(schema = @Schema(implementation = CommentDtos.CommentResponse.class))),
      @ApiResponse(responseCode = "401", description = "Missing or invalid JWT", content = @Content),
      @ApiResponse(responseCode = "403", description = "Access denied", content = @Content),
      @ApiResponse(responseCode = "404", description = "Comment not found", content = @Content)
  })
  public ResponseEntity<CommentDtos.CommentResponse> updateBody(
      @PathVariable final UUID boardId,
      @Parameter(description = "Comment UUID") @PathVariable final UUID id,
      @Valid @RequestBody final CommentDtos.CommentUpdateBodyRequest request) {
    return ResponseEntity.ok(service.updateBody(id, request));
  }

  @DeleteMapping("/{id}")
  @PreAuthorize("hasAnyAuthority('TENANT_OWNER', 'ADMIN')")
  @Operation(summary = "Delete a comment")
  @Parameter(name = "X-Tenant-ID", in = ParameterIn.HEADER, required = false)
  @ApiResponses({
      @ApiResponse(responseCode = "204", description = "Comment deleted", content = @Content),
      @ApiResponse(responseCode = "401", description = "Missing or invalid JWT", content = @Content),
      @ApiResponse(responseCode = "403", description = "Access denied", content = @Content),
      @ApiResponse(responseCode = "404", description = "Comment not found", content = @Content)
  })
  public ResponseEntity<Void> delete(
      @PathVariable final UUID boardId,
      @Parameter(description = "Comment UUID") @PathVariable final UUID id) {
    service.delete(id);
    return ResponseEntity.noContent().build();
  }

  private static boolean isPrivileged(final Jwt jwt) {
    final List<String> authorities = jwt.getClaimAsStringList(JwtClaimNames.AUTHORITIES);
    return authorities != null
           && (authorities.contains("TENANT_OWNER") || authorities.contains("ADMIN"));
  }
}
