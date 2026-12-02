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

package com.iqkv.docintelligence.salesroomservice.comment;

import java.util.List;
import java.util.UUID;

import com.iqkv.docintelligence.salesroomservice.board.Board;
import com.iqkv.docintelligence.salesroomservice.board.BoardMapper;
import com.iqkv.docintelligence.salesroomservice.board.BoardNotFoundException;
import com.iqkv.docintelligence.salesroomservice.board.BoardVenueMapper;
import com.iqkv.docintelligence.salesroomservice.board.BoardVenueNotFoundException;
import com.iqkv.docintelligence.salesroomservice.comment.dto.CommentDtoMapper;
import com.iqkv.docintelligence.salesroomservice.comment.dto.CommentDtos;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * Use cases over {@code salesroom_comments}, backed by {@link CommentMapper}.
 *
 * <p>Authorship: the author is always the calling planner (JWT user_id) — the author side
 * and identity never come from the request body. Body updates are limited to the comment's
 * author, with a TENANT_OWNER / ADMIN override; posting and deleting require board
 * ownership.
 */
@Service
@Transactional
public class CommentServiceImpl implements CommentService {

  private final CommentMapper mapper;
  private final BoardMapper boardMapper;
  private final BoardVenueMapper boardVenueMapper;

  public CommentServiceImpl(final CommentMapper mapper, final BoardMapper boardMapper,
                            final BoardVenueMapper boardVenueMapper) {
    this.mapper = mapper;
    this.boardMapper = boardMapper;
    this.boardVenueMapper = boardVenueMapper;
  }

  @Override
  @Transactional(readOnly = true)
  public CommentDtos.CommentListResponse listByBoard(final UUID boardId, final UUID boardVenueId,
                                                     final boolean includeInternal) {
    requireBoard(boardId);
    final List<Comment> comments = boardVenueId != null
        ? mapper.findByBoardVenueId(boardVenueId, includeInternal)
        : mapper.findByBoardId(boardId, includeInternal);
    return new CommentDtos.CommentListResponse(
        comments.stream().map(CommentDtoMapper::toResponse).toList());
  }

  @Override
  @Transactional(readOnly = true)
  public CommentDtos.CommentCountResponse countByBoard(final UUID boardId,
                                                        final UUID boardVenueId,
                                                        final boolean includeInternal) {
    requireBoard(boardId);
    final long total;
    if (boardVenueId == null) {
      total = mapper.countByBoardId(boardId, includeInternal);
    } else {
      boardVenueMapper.findByBoardIdAndId(boardId, boardVenueId)
          .orElseThrow(() -> new BoardVenueNotFoundException(boardVenueId));
      total = mapper.countByBoardVenueId(boardId, boardVenueId, includeInternal);
    }
    return new CommentDtos.CommentCountResponse(boardId, boardVenueId, total);
  }

  @Override
  public CommentDtos.CommentResponse create(final UUID boardId,
                                             final CommentDtos.CommentCreateRequest request,
                                             final UUID actorId, final boolean canEditAny) {
    requireOwnedBoard(boardId, actorId, canEditAny);
    if (request.boardVenueId() != null
        && boardVenueMapper.findByBoardIdAndId(boardId, request.boardVenueId()).isEmpty()) {
      throw new CommentNotFoundException(request.boardVenueId());
    }
    final Comment c = CommentDtoMapper.toEntity(boardId, actorId, request);
    mapper.insert(c);
    return CommentDtoMapper.toResponse(require(boardId, c.getId()));
  }

  @Override
  public CommentDtos.CommentResponse updateBody(final UUID boardId, final UUID id,
                                                 final CommentDtos.CommentUpdateBodyRequest request,
                                                 final UUID actorId, final boolean canEditAny) {
    final Comment comment = require(boardId, id);
    if (!canEditAny && !actorId.equals(comment.getAuthorUserId())) {
      throw new AccessDeniedException("Only the comment author may edit this comment.");
    }
    mapper.updateBody(id, request.body());
    return CommentDtoMapper.toResponse(require(boardId, id));
  }

  @Override
  public void delete(final UUID boardId, final UUID id,
                     final UUID actorId, final boolean canEditAny) {
    final Comment comment = require(boardId, id);
    if (!canEditAny && !actorId.equals(comment.getAuthorUserId())) {
      throw new AccessDeniedException("Only the comment author may delete this comment.");
    }
    mapper.deleteById(id);
  }

  private Board requireBoard(final UUID boardId) {
    return boardMapper.findById(boardId)
        .orElseThrow(() -> new BoardNotFoundException(boardId));
  }

  private void requireOwnedBoard(final UUID boardId, final UUID actorId, final boolean canEditAny) {
    final Board board = requireBoard(boardId);
    if (!canEditAny && !board.getCreatedBy().equals(actorId)) {
      throw new AccessDeniedException("Only the board creator may post on this board.");
    }
  }

  private Comment require(final UUID boardId, final UUID id) {
    return mapper.findByBoardIdAndId(boardId, id)
        .orElseThrow(() -> new CommentNotFoundException(id));
  }
}
