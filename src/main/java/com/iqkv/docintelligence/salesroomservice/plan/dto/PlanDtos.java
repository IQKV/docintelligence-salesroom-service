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
