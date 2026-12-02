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

package com.iqkv.docintelligence.salesroomservice.activity;

import java.util.UUID;

import com.iqkv.docintelligence.salesroomservice.activity.dto.ActivityDtos;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.enums.ParameterIn;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

/**
 * Tenant-facing REST surface for the activity feed
 * ({@code /api/v1/salesroom/boards/{boardId}/activity}).
 */
@RestController
@RequestMapping("/api/v1/salesroom/boards/{boardId}/activity")
@Tag(name = "Salesroom Activity", description = "Append-only engagement feed for a salesroom board")
@SecurityRequirement(name = "bearerAuth")
public class ActivityRestResource {

  private final ActivityService service;

  public ActivityRestResource(final ActivityService service) {
    this.service = service;
  }

  @GetMapping
  @PreAuthorize("hasAnyAuthority('MEMBER', 'TENANT_OWNER', 'ADMIN')")
  @Operation(summary = "List activity events for a board")
  @Parameter(name = "X-Tenant-ID", in = ParameterIn.HEADER, required = false)
  @ApiResponses({
      @ApiResponse(responseCode = "200", description = "Activity feed",
                   content = @Content(schema = @Schema(implementation = ActivityDtos.ActivityFeedResponse.class))),
      @ApiResponse(responseCode = "401", description = "Missing or invalid JWT", content = @Content),
      @ApiResponse(responseCode = "403", description = "Access denied", content = @Content)
  })
  public ResponseEntity<ActivityDtos.ActivityFeedResponse> list(
      @Parameter(description = "Board UUID") @PathVariable final UUID boardId,
      @RequestParam(required = false) final String eventType,
      @RequestParam(defaultValue = "50") final int limit,
      @RequestParam(defaultValue = "0") final int offset) {
    return ResponseEntity.ok(service.listByBoard(boardId, eventType, limit, offset));
  }

  @GetMapping("/count")
  @PreAuthorize("hasAnyAuthority('MEMBER', 'TENANT_OWNER', 'ADMIN')")
  @Operation(summary = "Count activity events for a board",
             description = "Optionally filters the tenant-scoped count by eventType.")
  @Parameter(name = "X-Tenant-ID", in = ParameterIn.HEADER, required = false)
  @ApiResponses({
      @ApiResponse(responseCode = "200", description = "Activity count",
                   content = @Content(schema = @Schema(implementation = ActivityDtos.ActivityCountResponse.class))),
      @ApiResponse(responseCode = "401", description = "Missing or invalid JWT", content = @Content),
      @ApiResponse(responseCode = "403", description = "Access denied", content = @Content),
      @ApiResponse(responseCode = "404", description = "Board not found", content = @Content)
  })
  public ResponseEntity<ActivityDtos.ActivityCountResponse> count(
      @Parameter(description = "Board UUID") @PathVariable final UUID boardId,
      @RequestParam(required = false) final String eventType) {
    return ResponseEntity.ok(service.countByBoard(boardId, eventType));
  }
}
