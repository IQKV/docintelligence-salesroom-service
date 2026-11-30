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

package com.iqkv.docintelligence.salesroomservice.board;

import java.util.UUID;

import com.iqkv.docintelligence.salesroomservice.board.dto.BoardDtoMapper;
import com.iqkv.docintelligence.salesroomservice.board.dto.BoardDtos;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * Use cases over {@code salesroom_boards} and {@code salesroom_board_venues}, backed by
 * {@link BoardMapper} and {@link BoardVenueMapper}.
 */
@Service
@Transactional
public class BoardServiceImpl implements BoardService {

  private final BoardMapper boardMapper;
  private final BoardVenueMapper boardVenueMapper;

  public BoardServiceImpl(final BoardMapper boardMapper, final BoardVenueMapper boardVenueMapper) {
    this.boardMapper = boardMapper;
    this.boardVenueMapper = boardVenueMapper;
  }

  @Override
  @Transactional(readOnly = true)
  public BoardDtos.BoardListResponse listByPlanner(final UUID createdBy, final String status,
                                                   final int limit, final int offset) {
    final var items = boardMapper.findByCreatedBy(createdBy, status, limit, offset);
    final long total = boardMapper.countByCreatedBy(createdBy, status);
    return new BoardDtos.BoardListResponse(
        items.stream().map(BoardDtoMapper::toResponse).toList(), total);
  }

  @Override
  @Transactional(readOnly = true)
  public BoardDtos.BoardResponse getById(final UUID id) {
    return BoardDtoMapper.toResponse(requireBoard(id));
  }

  @Override
  @Transactional(readOnly = true)
  public BoardDtos.BoardResponse getBySlug(final String slug) {
    return BoardDtoMapper.toResponse(
        boardMapper.findBySlug(slug).orElseThrow(() -> new BoardNotFoundException(slug)));
  }

  @Override
  public BoardDtos.BoardResponse create(final BoardDtos.BoardCreateRequest request,
                                        final UUID createdBy) {
    final Board board = BoardDtoMapper.toEntity(request, createdBy);
    boardMapper.insert(board);
    return BoardDtoMapper.toResponse(requireBoard(board.getId()));
  }

  @Override
  public BoardDtos.BoardResponse patch(final UUID id, final BoardDtos.BoardPatchRequest request) {
    requireBoard(id);
    if (request.title() != null) {
      boardMapper.updateTitle(id, request.title());
    }
    if (request.eventContext() != null) {
      boardMapper.updateEventContext(id, request.eventContext());
    }
    if (request.branding() != null) {
      boardMapper.updateBranding(id, request.branding());
    }
    if (request.formFields() != null) {
      boardMapper.updateFormFields(id, request.formFields());
    }
    return BoardDtoMapper.toResponse(requireBoard(id));
  }

  @Override
  public void delete(final UUID id) {
    requireBoard(id);
    boardVenueMapper.deleteByBoardId(id);
    boardMapper.deleteById(id);
  }

  // ─── Board venues ──────────────────────────────────────────────────────────

  @Override
  @Transactional(readOnly = true)
  public BoardDtos.BoardVenueListResponse listVenues(final UUID boardId) {
    requireBoard(boardId);
    return new BoardDtos.BoardVenueListResponse(
        boardVenueMapper.findByBoardId(boardId).stream()
            .map(BoardDtoMapper::toVenueResponse)
            .toList());
  }

  @Override
  @Transactional(readOnly = true)
  public BoardDtos.BoardVenueResponse getVenue(final UUID boardVenueId) {
    return BoardDtoMapper.toVenueResponse(requireBoardVenue(boardVenueId));
  }

  @Override
  public BoardDtos.BoardVenueResponse addVenue(final UUID boardId,
                                               final BoardDtos.BoardVenueAddRequest request) {
    requireBoard(boardId);
    final BoardVenue bv = BoardDtoMapper.toVenueEntity(request, boardId);
    boardVenueMapper.insert(bv);
    return BoardDtoMapper.toVenueResponse(requireBoardVenue(bv.getId()));
  }

  @Override
  public BoardDtos.BoardVenueResponse patchVenue(final UUID boardVenueId,
                                                 final BoardDtos.BoardVenuePatchRequest request) {
    requireBoardVenue(boardVenueId);
    if (request.annotation() != null) {
      boardVenueMapper.updateAnnotation(boardVenueId, request.annotation());
    }
    if (request.options() != null) {
      boardVenueMapper.updateOptions(boardVenueId, request.options());
    }
    if (request.media() != null) {
      boardVenueMapper.updateMedia(boardVenueId, request.media());
    }
    if (request.position() != null) {
      boardVenueMapper.updatePosition(boardVenueId, request.position());
    }
    return BoardDtoMapper.toVenueResponse(requireBoardVenue(boardVenueId));
  }

  @Override
  public void removeVenue(final UUID boardVenueId) {
    requireBoardVenue(boardVenueId);
    boardVenueMapper.deleteById(boardVenueId);
  }

  private Board requireBoard(final UUID id) {
    return boardMapper.findById(id).orElseThrow(() -> new BoardNotFoundException(id));
  }

  private BoardVenue requireBoardVenue(final UUID id) {
    return boardVenueMapper.findById(id).orElseThrow(() -> new BoardVenueNotFoundException(id));
  }
}
