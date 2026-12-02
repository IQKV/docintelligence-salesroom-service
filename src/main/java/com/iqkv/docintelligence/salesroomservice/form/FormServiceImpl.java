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

package com.iqkv.docintelligence.salesroomservice.form;

import java.util.UUID;

import com.iqkv.docintelligence.salesroomservice.board.Board;
import com.iqkv.docintelligence.salesroomservice.board.BoardMapper;
import com.iqkv.docintelligence.salesroomservice.board.BoardNotFoundException;
import com.iqkv.docintelligence.salesroomservice.form.dto.FormDtoMapper;
import com.iqkv.docintelligence.salesroomservice.form.dto.FormDtos;
import com.iqkv.docintelligence.salesroomservice.participant.ParticipantMapper;
import com.iqkv.docintelligence.salesroomservice.shared.exception.BadRequestException;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * Use cases over {@code salesroom_form_answers}, backed by {@link FormAnswerMapper}.
 */
@Service
@Transactional
public class FormServiceImpl implements FormService {

  private final FormAnswerMapper mapper;
  private final BoardMapper boardMapper;
  private final ParticipantMapper participantMapper;

  public FormServiceImpl(final FormAnswerMapper mapper, final BoardMapper boardMapper,
                         final ParticipantMapper participantMapper) {
    this.mapper = mapper;
    this.boardMapper = boardMapper;
    this.participantMapper = participantMapper;
  }

  @Override
  @Transactional(readOnly = true)
  public FormDtos.FormAnswerListResponse listByBoard(final UUID boardId) {
    requireBoard(boardId);
    return new FormDtos.FormAnswerListResponse(
        mapper.findByBoardId(boardId).stream().map(FormDtoMapper::toResponse).toList());
  }

  @Override
  @Transactional(readOnly = true)
  public FormDtos.FormAnswerCountResponse countByBoard(final UUID boardId) {
    requireBoard(boardId);
    return new FormDtos.FormAnswerCountResponse(boardId, mapper.countByBoardId(boardId));
  }

  @Override
  public FormDtos.FormAnswerResponse submit(final UUID boardId,
                                             final FormDtos.FormAnswerSubmitRequest request,
                                             final UUID actorId, final boolean canEditAny) {
    requireOwnedBoard(boardId, actorId, canEditAny);
    if (request.participantId() != null
        && participantMapper.findByBoardIdAndId(boardId, request.participantId()).isEmpty()) {
      throw new BadRequestException(
          "Participant " + request.participantId() + " is not part of board " + boardId + ".");
    }
    final FormAnswer answer = FormDtoMapper.toEntity(boardId, request);
    mapper.upsert(answer);
    final FormAnswer persisted =
        mapper.findByBoardIdAndFieldKey(boardId, request.fieldKey())
            .orElseThrow(() -> new FormAnswerNotFoundException(answer.getId()));
    return FormDtoMapper.toResponse(persisted);
  }

  @Override
  public void delete(final UUID boardId, final UUID id,
                     final UUID actorId, final boolean canEditAny) {
    requireOwnedBoard(boardId, actorId, canEditAny);
    mapper.findByBoardIdAndId(boardId, id)
        .orElseThrow(() -> new FormAnswerNotFoundException(id));
    mapper.deleteById(id);
  }

  private Board requireBoard(final UUID boardId) {
    return boardMapper.findById(boardId)
        .orElseThrow(() -> new BoardNotFoundException(boardId));
  }

  private void requireOwnedBoard(final UUID boardId, final UUID actorId, final boolean canEditAny) {
    final Board board = requireBoard(boardId);
    if (!canEditAny && !board.getCreatedBy().equals(actorId)) {
      throw new AccessDeniedException("Only the board creator may modify this board's form answers.");
    }
  }
}
