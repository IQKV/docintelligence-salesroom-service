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
