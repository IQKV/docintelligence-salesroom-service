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

import com.iqkv.docintelligence.salesroomservice.selection.dto.SelectionDtoMapper;
import com.iqkv.docintelligence.salesroomservice.selection.dto.SelectionDtos;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * Use cases over {@code salesroom_selections}, backed by {@link SelectionMapper}.
 */
@Service
@Transactional
public class SelectionServiceImpl implements SelectionService {

  private final SelectionMapper mapper;

  public SelectionServiceImpl(final SelectionMapper mapper) {
    this.mapper = mapper;
  }

  @Override
  @Transactional(readOnly = true)
  public SelectionDtos.SelectionListResponse listByBoard(final UUID boardId) {
    return new SelectionDtos.SelectionListResponse(
        mapper.findByBoardId(boardId).stream().map(SelectionDtoMapper::toResponse).toList());
  }

  @Override
  @Transactional(readOnly = true)
  public SelectionDtos.SelectionListResponse listByBoardVenue(final UUID boardVenueId) {
    return new SelectionDtos.SelectionListResponse(
        mapper.findByBoardVenueId(boardVenueId).stream().map(SelectionDtoMapper::toResponse).toList());
  }

  @Override
  public SelectionDtos.SelectionResponse upsert(final SelectionDtos.SelectionUpsertRequest request) {
    final Selection s = SelectionDtoMapper.toEntity(request);
    mapper.upsert(s);
    // Re-fetch by participantId + boardVenueId to get the final row.
    return mapper.findByParticipantId(request.participantId()).stream()
        .filter(r -> r.getBoardVenueId().equals(request.boardVenueId()))
        .findFirst()
        .map(SelectionDtoMapper::toResponse)
        .orElseGet(() -> SelectionDtoMapper.toResponse(s));
  }
}
