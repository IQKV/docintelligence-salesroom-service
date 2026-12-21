package com.iqkv.docintelligence.salesroomservice.plan.dto;

import java.util.UUID;

import com.iqkv.docintelligence.salesroomservice.plan.PlanItem;

/**
 * Static translation between {@link PlanItem} rows and {@link PlanDtos} records.
 */
public final class PlanDtoMapper {

  private PlanDtoMapper() {
  }

  public static PlanDtos.PlanItemResponse toResponse(final PlanItem item) {
    return new PlanDtos.PlanItemResponse(
        item.getId(), item.getBoardId(), item.getTitle(), item.getOwnerSide(),
        item.getDueDate(), item.isDone(), item.getPosition(),
        item.getCreatedAt(), item.getUpdatedAt());
  }

  public static PlanItem toEntity(final UUID boardId, final PlanDtos.PlanItemCreateRequest request) {
    final PlanItem item = new PlanItem();
    item.setId(UUID.randomUUID());
    item.setBoardId(boardId);
    item.setTitle(request.title());
    item.setOwnerSide(request.ownerSide());
    item.setDueDate(request.dueDate());
    item.setPosition(request.position() != null ? request.position() : 0);
    return item;
  }
}
