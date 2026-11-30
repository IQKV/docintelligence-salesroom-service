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

import com.iqkv.docintelligence.salesroomservice.board.dto.BoardDtos;

/**
 * Use cases over {@code salesroom_boards} and {@code salesroom_board_venues}.
 *
 * <p>Every method that takes an id throws {@link BoardNotFoundException} or
 * {@link BoardVenueNotFoundException} when the row does not exist. The {@code createdBy}
 * is always resolved from the caller's JWT by the REST resource and never trusted from the
 * request body.
 */
public interface BoardService {

  BoardDtos.BoardListResponse listByPlanner(UUID createdBy, String status, int limit, int offset);

  BoardDtos.BoardResponse getById(UUID id);

  BoardDtos.BoardResponse getBySlug(String slug);

  BoardDtos.BoardResponse create(BoardDtos.BoardCreateRequest request, UUID createdBy);

  BoardDtos.BoardResponse patch(UUID id, BoardDtos.BoardPatchRequest request);

  void delete(UUID id);

  // ─── Board venues ─────────────────────────────────────────────────────────

  BoardDtos.BoardVenueListResponse listVenues(UUID boardId);

  BoardDtos.BoardVenueResponse getVenue(UUID boardVenueId);

  BoardDtos.BoardVenueResponse addVenue(UUID boardId, BoardDtos.BoardVenueAddRequest request);

  BoardDtos.BoardVenueResponse patchVenue(UUID boardVenueId, BoardDtos.BoardVenuePatchRequest request);

  void removeVenue(UUID boardVenueId);
}
