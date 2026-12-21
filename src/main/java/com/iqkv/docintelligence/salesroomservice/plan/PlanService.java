package com.iqkv.docintelligence.salesroomservice.plan;

import java.util.UUID;

import com.iqkv.docintelligence.salesroomservice.plan.dto.PlanDtos;

/**
 * Use cases over {@code salesroom_plan_items}.
 *
 * <p>Listing is open to any tenant member. Mutations require the caller to be the board's
 * creator, unless {@code canEditAny} is set (TENANT_OWNER / ADMIN override). Rows resolve
 * strictly within the given board.
 */
public interface PlanService {

  PlanDtos.PlanItemListResponse listByBoard(UUID boardId);

  PlanDtos.PlanItemCountResponse countByBoard(UUID boardId);

  PlanDtos.PlanItemResponse getById(UUID boardId, UUID id);

  PlanDtos.PlanItemResponse create(UUID boardId, PlanDtos.PlanItemCreateRequest request,
                                   UUID actorId, boolean canEditAny);

  PlanDtos.PlanItemResponse patch(UUID boardId, UUID id, PlanDtos.PlanItemPatchRequest request,
                                  UUID actorId, boolean canEditAny);

  void delete(UUID boardId, UUID id, UUID actorId, boolean canEditAny);
}
