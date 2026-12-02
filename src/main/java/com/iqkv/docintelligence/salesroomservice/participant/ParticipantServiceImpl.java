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

package com.iqkv.docintelligence.salesroomservice.participant;

import java.util.UUID;

import com.iqkv.docintelligence.salesroomservice.board.Board;
import com.iqkv.docintelligence.salesroomservice.board.BoardMapper;
import com.iqkv.docintelligence.salesroomservice.board.BoardNotFoundException;
import com.iqkv.docintelligence.salesroomservice.participant.dto.ParticipantDtoMapper;
import com.iqkv.docintelligence.salesroomservice.participant.dto.ParticipantDtos;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * Use cases over {@code salesroom_participants}, backed by {@link ParticipantMapper}.
 *
 * <p>Ownership: mutations are gated on the owning board's creator, with a
 * TENANT_OWNER / ADMIN override. Rows resolve strictly within the given board.
 */
@Service
@Transactional
public class ParticipantServiceImpl implements ParticipantService {

  private final ParticipantMapper mapper;
  private final BoardMapper boardMapper;

  public ParticipantServiceImpl(final ParticipantMapper mapper, final BoardMapper boardMapper) {
    this.mapper = mapper;
    this.boardMapper = boardMapper;
  }

  @Override
  @Transactional(readOnly = true)
  public ParticipantDtos.ParticipantListResponse listByBoard(final UUID boardId) {
    requireBoard(boardId);
    return new ParticipantDtos.ParticipantListResponse(
        mapper.findByBoardId(boardId).stream().map(ParticipantDtoMapper::toResponse).toList());
  }

  @Override
  @Transactional(readOnly = true)
  public ParticipantDtos.ParticipantCountResponse countByBoard(final UUID boardId) {
    requireBoard(boardId);
    return new ParticipantDtos.ParticipantCountResponse(boardId, mapper.countByBoardId(boardId));
  }

  @Override
  @Transactional(readOnly = true)
  public ParticipantDtos.ParticipantResponse getById(final UUID boardId, final UUID id) {
    return ParticipantDtoMapper.toResponse(require(boardId, id));
  }

  @Override
  public ParticipantDtos.ParticipantResponse create(final UUID boardId,
                                                     final ParticipantDtos.ParticipantCreateRequest request,
                                                     final UUID actorId, final boolean canEditAny) {
    requireOwnedBoard(boardId, actorId, canEditAny);
    final Participant p = ParticipantDtoMapper.toEntity(boardId, request);
    mapper.insert(p);
    return ParticipantDtoMapper.toResponse(require(boardId, p.getId()));
  }

  @Override
  public ParticipantDtos.ParticipantResponse patch(final UUID boardId, final UUID id,
                                                   final ParticipantDtos.ParticipantPatchRequest request,
                                                   final UUID actorId, final boolean canEditAny) {
    requireOwnedBoard(boardId, actorId, canEditAny);
    require(boardId, id);
    if (request.name() != null) {
      mapper.updateName(id, request.name());
    }
    if (request.role() != null) {
      mapper.updateRole(id, request.role());
    }
    if (request.emailGate() != null) {
      mapper.updateEmailGate(id, request.emailGate());
    }
    return ParticipantDtoMapper.toResponse(require(boardId, id));
  }

  @Override
  public void delete(final UUID boardId, final UUID id,
                     final UUID actorId, final boolean canEditAny) {
    requireOwnedBoard(boardId, actorId, canEditAny);
    require(boardId, id);
    mapper.deleteById(id);
  }

  private Board requireBoard(final UUID boardId) {
    return boardMapper.findById(boardId)
        .orElseThrow(() -> new BoardNotFoundException(boardId));
  }

  private void requireOwnedBoard(final UUID boardId, final UUID actorId, final boolean canEditAny) {
    final Board board = requireBoard(boardId);
    if (!canEditAny && !board.getCreatedBy().equals(actorId)) {
      throw new AccessDeniedException("Only the board creator may modify this board's participants.");
    }
  }

  private Participant require(final UUID boardId, final UUID id) {
    return mapper.findByBoardIdAndId(boardId, id)
        .orElseThrow(() -> new ParticipantNotFoundException(id));
  }
}
