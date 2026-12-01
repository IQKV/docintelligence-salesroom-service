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

import java.util.UUID;

import com.iqkv.docintelligence.salesroomservice.selection.Selection;

/**
 * Static translation between {@link Selection} rows and {@link SelectionDtos} records.
 */
public final class SelectionDtoMapper {

  private SelectionDtoMapper() {
  }

  public static SelectionDtos.SelectionResponse toResponse(final Selection s) {
    return new SelectionDtos.SelectionResponse(
        s.getId(), s.getBoardId(), s.getBoardVenueId(), s.getParticipantId(),
        s.getState(), s.getCreatedAt(), s.getUpdatedAt());
  }

  public static Selection toEntity(final UUID boardId,
                                   final SelectionDtos.SelectionUpsertRequest request) {
    final Selection s = new Selection();
    s.setId(UUID.randomUUID());
    s.setBoardId(boardId);
    s.setBoardVenueId(request.boardVenueId());
    s.setParticipantId(request.participantId());
    s.setState(request.state());
    return s;
  }
}
