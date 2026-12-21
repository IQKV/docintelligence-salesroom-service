package com.iqkv.docintelligence.salesroomservice.selection;

import java.util.UUID;

import com.iqkv.docintelligence.salesroomservice.selection.dto.SelectionDtos;

/**
 * Use cases over {@code salesroom_selections}.
 *
 * <p>Listing is open to any tenant member. Upserting requires board ownership (the planner
 * records a selection on the client's behalf on this surface); both the board venue and the
 * participant must belong to the given board.
 */
public interface SelectionService {

  SelectionDtos.SelectionListResponse listByBoard(UUID boardId);

  SelectionDtos.SelectionCountResponse countByBoard(UUID boardId);

  /**
   * Upserts state on {@code (participant_id, board_venue_id)}, both validated against the board.
   */
  SelectionDtos.SelectionResponse upsert(UUID boardId, SelectionDtos.SelectionUpsertRequest request,
                                         UUID actorId, boolean canEditAny);
}
