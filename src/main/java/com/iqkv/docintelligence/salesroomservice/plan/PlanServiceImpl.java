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

package com.iqkv.docintelligence.salesroomservice.plan;

import java.util.UUID;

import com.iqkv.docintelligence.salesroomservice.board.Board;
import com.iqkv.docintelligence.salesroomservice.board.BoardMapper;
import com.iqkv.docintelligence.salesroomservice.board.BoardNotFoundException;
import com.iqkv.docintelligence.salesroomservice.plan.dto.PlanDtoMapper;
import com.iqkv.docintelligence.salesroomservice.plan.dto.PlanDtos;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * Use cases over {@code salesroom_plan_items}, backed by {@link PlanItemMapper}.
 */
@Service
@Transactional
public class PlanServiceImpl implements PlanService {

  private final PlanItemMapper mapper;
  private final BoardMapper boardMapper;

  public PlanServiceImpl(final PlanItemMapper mapper, final BoardMapper boardMapper) {
    this.mapper = mapper;
    this.boardMapper = boardMapper;
  }

  @Override
  @Transactional(readOnly = true)
  public PlanDtos.PlanItemListResponse listByBoard(final UUID boardId) {
    requireBoard(boardId);
    return new PlanDtos.PlanItemListResponse(
        mapper.findByBoardId(boardId).stream().map(PlanDtoMapper::toResponse).toList());
  }

  @Override
  @Transactional(readOnly = true)
  public PlanDtos.PlanItemCountResponse countByBoard(final UUID boardId) {
    requireBoard(boardId);
    return new PlanDtos.PlanItemCountResponse(boardId, mapper.countByBoardId(boardId));
  }

  @Override
  @Transactional(readOnly = true)
  public PlanDtos.PlanItemResponse getById(final UUID boardId, final UUID id) {
    return PlanDtoMapper.toResponse(require(boardId, id));
  }

  @Override
  public PlanDtos.PlanItemResponse create(final UUID boardId,
                                          final PlanDtos.PlanItemCreateRequest request,
                                          final UUID actorId, final boolean canEditAny) {
    requireOwnedBoard(boardId, actorId, canEditAny);
    final PlanItem item = PlanDtoMapper.toEntity(boardId, request);
    mapper.insert(item);
    return PlanDtoMapper.toResponse(require(boardId, item.getId()));
  }

  @Override
  public PlanDtos.PlanItemResponse patch(final UUID boardId, final UUID id,
                                         final PlanDtos.PlanItemPatchRequest request,
                                         final UUID actorId, final boolean canEditAny) {
    requireOwnedBoard(boardId, actorId, canEditAny);
    require(boardId, id);
    if (request.title() != null) {
      mapper.updateTitle(id, request.title());
    }
    if (request.ownerSide() != null) {
      mapper.updateOwnerSide(id, request.ownerSide());
    }
    if (request.dueDate() != null) {
      mapper.updateDueDate(id, request.dueDate());
    }
    if (request.done() != null) {
      mapper.updateDone(id, request.done());
    }
    if (request.position() != null) {
      mapper.updatePosition(id, request.position());
    }
    return PlanDtoMapper.toResponse(require(boardId, id));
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
      throw new AccessDeniedException("Only the board creator may modify this board's plan.");
    }
  }

  private PlanItem require(final UUID boardId, final UUID id) {
    return mapper.findByBoardIdAndId(boardId, id)
        .orElseThrow(() -> new PlanItemNotFoundException(id));
  }
}
