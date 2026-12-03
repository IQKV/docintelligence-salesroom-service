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
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * Platform-admin surface for board approvals
 * ({@code /api/v1/salesroom/admin/{tenantKey}/boards/{boardId}/approval}).
 *
 * <p>Requests are scoped to the tenant named in {@code {tenantKey}}: the controller sets
 * {@code TenantContext} so queries route to {@code t_{tenantKey}}. The path is under
 * {@code /admin/}, so {@code TenantExtractionFilter} does not run and {@code SecurityConfig}
 * enforces {@code PLATFORM_ADMIN}. The approval snapshot is still assembled by the service
 * from live board data, and mutations bypass the creator-ownership check.
 */
@RestController
@RequestMapping("/api/v1/salesroom/admin/{tenantKey}/boards/{boardId}/approval")
@Tag(name = "Admin Salesroom Approval", description = "Platform-admin access to tenant board approval snapshots")
@SecurityRequirement(name = "bearerAuth")
@PreAuthorize("hasAuthority('PLATFORM_ADMIN')")
public class AdminApprovalRestResource {

  private final ApprovalService service;

  public AdminApprovalRestResource(final ApprovalService service) {
    this.service = service;
  }

  @GetMapping
  @Operation(summary = "Get the approval record for a tenant board (platform admin)")
  @ApiResponses({
      @ApiResponse(responseCode = "200", description = "Approval record found",
                   content = @Content(schema = @Schema(implementation = ApprovalDtos.ApprovalResponse.class))),
      @ApiResponse(responseCode = "401", description = "Missing or invalid JWT", content = @Content),
      @ApiResponse(responseCode = "403", description = "Access denied — PLATFORM_ADMIN authority required", content = @Content),
      @ApiResponse(responseCode = "404", description = "Board not yet approved", content = @Content)
  })
  public ResponseEntity<ApprovalDtos.ApprovalResponse> get(
      @Parameter(description = "8-char tenant key") @PathVariable final String tenantKey,
      @Parameter(description = "Board UUID") @PathVariable final UUID boardId) {
    try {
      TenantContext.setCurrentTenant(tenantKey);
      return ResponseEntity.ok(service.getByBoard(boardId));
    } finally {
      TenantContext.clear();
    }
  }

  @PostMapping
  @Operation(summary = "Approve a tenant board (platform admin)")
  @ApiResponses({
      @ApiResponse(responseCode = "201", description = "Board approved",
                   content = @Content(schema = @Schema(implementation = ApprovalDtos.ApprovalResponse.class))),
      @ApiResponse(responseCode = "400", description = "Board already approved or invalid participant/venue", content = @Content),
      @ApiResponse(responseCode = "401", description = "Missing or invalid JWT", content = @Content),
      @ApiResponse(responseCode = "403", description = "Access denied — PLATFORM_ADMIN authority required", content = @Content),
      @ApiResponse(responseCode = "404", description = "Board not found", content = @Content)
  })
  public ResponseEntity<ApprovalDtos.ApprovalResponse> approve(
      @Parameter(description = "8-char tenant key") @PathVariable final String tenantKey,
      @AuthenticationPrincipal final Jwt jwt,
      @Parameter(description = "Board UUID") @PathVariable final UUID boardId,
      @Valid @RequestBody final ApprovalDtos.ApprovalCreateRequest request) {
    try {
      TenantContext.setCurrentTenant(tenantKey);
      return ResponseEntity.status(HttpStatus.CREATED)
          .body(service.approve(boardId, request, callerId(jwt), true));
    } finally {
      TenantContext.clear();
    }
  }

  private static UUID callerId(final Jwt jwt) {
    return UUID.fromString(jwt.getClaimAsString(JwtClaimNames.USER_ID));
  }
}
