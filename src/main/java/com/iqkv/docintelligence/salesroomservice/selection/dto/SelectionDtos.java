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

package com.iqkv.docintelligence.salesroomservice.selection.dto;

import jakarta.validation.constraints.NotNull;
import java.time.Instant;
import java.util.List;
import java.util.UUID;

/**
 * Request and response records for the selection surface.
 */
public final class SelectionDtos {

  private SelectionDtos() {
  }

  public record SelectionResponse(
      UUID id,
      UUID boardId,
      UUID boardVenueId,
      UUID participantId,
      String state,
      Instant createdAt,
      Instant updatedAt) {
  }

  public record SelectionListResponse(List<SelectionResponse> items) {
  }

  public record SelectionCountResponse(UUID boardId, long total) {
  }

  /**
   * Payload for {@code POST /selections} — upserts state on {@code (participant_id, board_venue_id)}.
   * The board comes from the path; both the venue and the participant must belong to it.
   * State must be one of: FAVOURITE, MAYBE, REJECTED, CHOSEN.
   */
  public record SelectionUpsertRequest(
      @NotNull UUID boardVenueId,
      @NotNull UUID participantId,
      @NotNull String state) {
  }
}
