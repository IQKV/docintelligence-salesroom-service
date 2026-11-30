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

package com.iqkv.docintelligence.salesroomservice.approval;

import jakarta.validation.Valid;
import java.util.UUID;

import com.iqkv.docintelligence.salesroomservice.approval.dto.ApprovalDtos;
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
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * Tenant-facing REST surface for board approvals
 * ({@code /api/v1/salesroom/boards/{boardId}/approval}).
 *
 * <p>Approval is a one-time write that freezes the board. The GET endpoint returns the
 * immutable approval record; the POST endpoint records it, flips the board status to
 * {@code APPROVED}, and returns 409 if already approved.
 */
@RestController
@RequestMapping("/api/v1/salesroom/boards/{boardId}/approval")
@Tag(name = "Salesroom Approval", description = "Immutable client approval snapshot for a salesroom board")
@SecurityRequirement(name = "bearerAuth")
public class ApprovalRestResource {

  private final ApprovalService service;

  public ApprovalRestResource(final ApprovalService service) {
    this.service = service;
  }

  @GetMapping
  @PreAuthorize("hasAnyAuthority('MEMBER', 'TENANT_OWNER', 'ADMIN')")
  @Operation(
      summary = "Get the approval record for a board",
      description = "Returns the immutable approval snapshot. Responds 404 when the board has not been approved yet.")
  @Parameter(name = "X-Tenant-ID", in = ParameterIn.HEADER, required = false)
  @ApiResponses({
      @ApiResponse(responseCode = "200", description = "Approval record found",
                   content = @Content(schema = @Schema(implementation = ApprovalDtos.ApprovalResponse.class))),
      @ApiResponse(responseCode = "401", description = "Missing or invalid JWT", content = @Content),
      @ApiResponse(responseCode = "403", description = "Access denied", content = @Content),
      @ApiResponse(responseCode = "404", description = "Board not yet approved", content = @Content)
  })
  public ResponseEntity<ApprovalDtos.ApprovalResponse> get(
      @Parameter(description = "Board UUID") @PathVariable final UUID boardId) {
    return ResponseEntity.ok(service.getByBoard(boardId));
  }

  @PostMapping
  @PreAuthorize("hasAnyAuthority('MEMBER', 'TENANT_OWNER', 'ADMIN')")
  @Operation(
      summary = "Approve a board",
      description = "Records the client approval, freezes a content hash and full snapshot, "
                    + "and sets the board status to APPROVED. Idempotent in the sense that "
                    + "a second call returns 400 — approval cannot be re-recorded.")
  @Parameter(name = "X-Tenant-ID", in = ParameterIn.HEADER, required = false)
  @ApiResponses({
      @ApiResponse(responseCode = "201", description = "Board approved",
                   content = @Content(schema = @Schema(implementation = ApprovalDtos.ApprovalResponse.class))),
      @ApiResponse(responseCode = "400", description = "Board already approved", content = @Content),
      @ApiResponse(responseCode = "401", description = "Missing or invalid JWT", content = @Content),
      @ApiResponse(responseCode = "403", description = "Access denied", content = @Content),
      @ApiResponse(responseCode = "404", description = "Board not found", content = @Content)
  })
  public ResponseEntity<ApprovalDtos.ApprovalResponse> approve(
      @Parameter(description = "Board UUID") @PathVariable final UUID boardId,
      @Valid @RequestBody final ApprovalDtos.ApprovalCreateRequest request) {
    return ResponseEntity.status(HttpStatus.CREATED).body(service.approve(boardId, request));
  }
}
