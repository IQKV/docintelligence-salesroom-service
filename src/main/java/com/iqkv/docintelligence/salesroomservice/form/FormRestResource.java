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

package com.iqkv.docintelligence.salesroomservice.form;

import jakarta.validation.Valid;
import java.util.UUID;

import com.iqkv.docintelligence.salesroomservice.form.dto.FormDtos;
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
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * Tenant-facing REST surface for form answers
 * ({@code /api/v1/salesroom/boards/{boardId}/form}).
 */
@RestController
@RequestMapping("/api/v1/salesroom/boards/{boardId}/form")
@Tag(name = "Salesroom Form", description = "Form answers on a salesroom board")
@SecurityRequirement(name = "bearerAuth")
public class FormRestResource {

  private final FormService service;

  public FormRestResource(final FormService service) {
    this.service = service;
  }

  @GetMapping
  @PreAuthorize("hasAnyAuthority('MEMBER', 'TENANT_OWNER', 'ADMIN')")
  @Operation(summary = "List form answers for a board")
  @Parameter(name = "X-Tenant-ID", in = ParameterIn.HEADER, required = false)
  @ApiResponses({
      @ApiResponse(responseCode = "200", description = "Form answer list",
                   content = @Content(schema = @Schema(implementation = FormDtos.FormAnswerListResponse.class))),
      @ApiResponse(responseCode = "401", description = "Missing or invalid JWT", content = @Content),
      @ApiResponse(responseCode = "403", description = "Access denied", content = @Content)
  })
  public ResponseEntity<FormDtos.FormAnswerListResponse> list(
      @Parameter(description = "Board UUID") @PathVariable final UUID boardId) {
    return ResponseEntity.ok(service.listByBoard(boardId));
  }

  @PostMapping
  @PreAuthorize("hasAnyAuthority('MEMBER', 'TENANT_OWNER', 'ADMIN')")
  @Operation(summary = "Submit a form answer (upserts on board + field key)")
  @Parameter(name = "X-Tenant-ID", in = ParameterIn.HEADER, required = false)
  @ApiResponses({
      @ApiResponse(responseCode = "200", description = "Answer submitted",
                   content = @Content(schema = @Schema(implementation = FormDtos.FormAnswerResponse.class))),
      @ApiResponse(responseCode = "400", description = "Validation failed", content = @Content),
      @ApiResponse(responseCode = "401", description = "Missing or invalid JWT", content = @Content),
      @ApiResponse(responseCode = "403", description = "Access denied", content = @Content)
  })
  public ResponseEntity<FormDtos.FormAnswerResponse> submit(
      @PathVariable final UUID boardId,
      @Valid @RequestBody final FormDtos.FormAnswerSubmitRequest request) {
    return ResponseEntity.ok(service.submit(request));
  }

  @DeleteMapping("/{id}")
  @PreAuthorize("hasAnyAuthority('TENANT_OWNER', 'ADMIN')")
  @Operation(summary = "Delete a form answer")
  @Parameter(name = "X-Tenant-ID", in = ParameterIn.HEADER, required = false)
  @ApiResponses({
      @ApiResponse(responseCode = "204", description = "Answer deleted", content = @Content),
      @ApiResponse(responseCode = "401", description = "Missing or invalid JWT", content = @Content),
      @ApiResponse(responseCode = "403", description = "Access denied", content = @Content),
      @ApiResponse(responseCode = "404", description = "Answer not found", content = @Content)
  })
  public ResponseEntity<Void> delete(
      @PathVariable final UUID boardId,
      @Parameter(description = "Form answer UUID") @PathVariable final UUID id) {
    service.delete(id);
    return ResponseEntity.noContent().build();
  }
}
