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

package com.iqkv.docintelligence.salesroomservice.plan.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import java.time.Instant;
import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

/**
 * Request and response records for the plan-of-record surface.
 */
public final class PlanDtos {

  private PlanDtos() {
  }

  public record PlanItemResponse(
      UUID id,
      UUID boardId,
      String title,
      String ownerSide,
      LocalDate dueDate,
      boolean done,
      int position,
      Instant createdAt,
      Instant updatedAt) {
  }

  public record PlanItemListResponse(List<PlanItemResponse> items) {
  }

  public record PlanItemCountResponse(UUID boardId, long total) {
  }

  public record PlanItemCreateRequest(
      @NotBlank String title,
      @NotNull String ownerSide,
      LocalDate dueDate,
      Integer position) {
  }

  public record PlanItemPatchRequest(
      String title,
      String ownerSide,
      LocalDate dueDate,
      Boolean done,
      Integer position) {
  }
}
