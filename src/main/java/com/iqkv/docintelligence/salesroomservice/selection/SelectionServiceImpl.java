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

import java.util.Set;
import java.util.UUID;

import com.iqkv.docintelligence.salesroomservice.board.Board;
import com.iqkv.docintelligence.salesroomservice.board.BoardMapper;
import com.iqkv.docintelligence.salesroomservice.board.BoardNotFoundException;
import com.iqkv.docintelligence.salesroomservice.board.BoardVenueMapper;
import com.iqkv.docintelligence.salesroomservice.participant.ParticipantMapper;
import com.iqkv.docintelligence.salesroomservice.selection.dto.SelectionDtoMapper;
import com.iqkv.docintelligence.salesroomservice.selection.dto.SelectionDtos;
import com.iqkv.docintelligence.salesroomservice.shared.exception.BadRequestException;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * Use cases over {@code salesroom_selections}, backed by {@link SelectionMapper}.
 *
 * <p>The board venue and the participant referenced by an upsert must both belong to the
 * given board; a mismatched pair is rejected rather than recorded.
 */
@Service
@Transactional
public class SelectionServiceImpl implements SelectionService {

  private static final Set<String> VALID_STATES = Set.of("FAVOURITE", "MAYBE", "REJECTED", "CHOSEN");

  private final SelectionMapper mapper;
  private final BoardMapper boardMapper;
  private final BoardVenueMapper boardVenueMapper;
  private final ParticipantMapper participantMapper;

  public SelectionServiceImpl(final SelectionMapper mapper, final BoardMapper boardMapper,
                              final BoardVenueMapper boardVenueMapper,
                              final ParticipantMapper participantMapper) {
    this.mapper = mapper;
    this.boardMapper = boardMapper;
    this.boardVenueMapper = boardVenueMapper;
    this.participantMapper = participantMapper;
  }

  @Override
  @Transactional(readOnly = true)
  public SelectionDtos.SelectionListResponse listByBoard(final UUID boardId) {
    requireBoard(boardId);
    return new SelectionDtos.SelectionListResponse(
        mapper.findByBoardId(boardId).stream().map(SelectionDtoMapper::toResponse).toList());
  }

  @Override
  @Transactional(readOnly = true)
  public SelectionDtos.SelectionCountResponse countByBoard(final UUID boardId) {
    requireBoard(boardId);
    return new SelectionDtos.SelectionCountResponse(boardId, mapper.countByBoardId(boardId));
  }

  @Override
  public SelectionDtos.SelectionResponse upsert(final UUID boardId,
                                                final SelectionDtos.SelectionUpsertRequest request,
                                                final UUID actorId, final boolean canEditAny) {
    final Board board = requireBoard(boardId);
    if (!canEditAny && !board.getCreatedBy().equals(actorId)) {
      throw new AccessDeniedException("Only the board creator may record selections.");
    }
    if (!VALID_STATES.contains(request.state())) {
      throw new BadRequestException(
          "Invalid selection state: " + request.state() + ". Must be one of " + VALID_STATES);
    }
    if (boardVenueMapper.findByBoardIdAndId(boardId, request.boardVenueId()).isEmpty()) {
      throw new BadRequestException(
          "Board venue " + request.boardVenueId() + " is not part of board " + boardId + ".");
    }
    if (participantMapper.findByBoardIdAndId(boardId, request.participantId()).isEmpty()) {
      throw new BadRequestException(
          "Participant " + request.participantId() + " is not part of board " + boardId + ".");
    }
    final Selection s = SelectionDtoMapper.toEntity(boardId, request);
    mapper.upsert(s);
    return mapper.findByParticipantAndBoardVenue(request.participantId(), request.boardVenueId())
        .map(SelectionDtoMapper::toResponse)
        .orElseGet(() -> SelectionDtoMapper.toResponse(s));
  }

  private Board requireBoard(final UUID boardId) {
    return boardMapper.findById(boardId)
        .orElseThrow(() -> new BoardNotFoundException(boardId));
  }
}
