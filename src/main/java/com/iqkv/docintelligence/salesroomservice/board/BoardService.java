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
 * <p>Reads are open to any tenant member. Mutations require the caller to be the board's
 * creator, unless {@code canEditAny} is set (TENANT_OWNER / ADMIN override). Mutations on a
 * board in status APPROVED or ARCHIVED are rejected — an approved board is frozen.
 *
 * <p>Every method that takes an id throws {@link BoardNotFoundException} or
 * {@link BoardVenueNotFoundException} when the row does not exist in the given board.
 */
public interface BoardService {

  BoardDtos.BoardListResponse listByPlanner(UUID createdBy, String status, int limit, int offset);

  /** Lists every board in the active tenant schema, for platform-admin oversight. */
  BoardDtos.BoardListResponse listByTenant(String status, int limit, int offset);

  /**
   * Lists every board in the active tenant schema that features the given catalog venue,
   * independent of creator, most recently updated first.
   */
  BoardDtos.BoardListResponse listByVenue(UUID venueId, String status, int limit, int offset);

  BoardDtos.BoardCountResponse countByTenant(String status);

  BoardDtos.BoardResponse getById(UUID id);

  BoardDtos.BoardResponse getBySlug(String slug);

  /**
   * Creates a board, enforcing the caller's plan quota for the board metric
   * ({@code salesroom.boards}). {@code planCode} is the JWT {@code plan_code} claim, or {@code null}
   * when the caller has no active subscription (treated as unlimited).
   */
  BoardDtos.BoardResponse create(BoardDtos.BoardCreateRequest request, UUID createdBy, String planCode);

  BoardDtos.BoardResponse patch(UUID id, BoardDtos.BoardPatchRequest request,
                                 UUID actorId, boolean canEditAny);

  void delete(UUID id, UUID actorId, boolean canEditAny);

  // ─── Board venues ─────────────────────────────────────────────────────────

  BoardDtos.BoardVenueListResponse listVenues(UUID boardId);

  BoardDtos.BoardVenueCountResponse countVenues(UUID boardId);

  BoardDtos.BoardVenueResponse getVenue(UUID boardId, UUID boardVenueId);

  BoardDtos.BoardVenueResponse addVenue(UUID boardId, BoardDtos.BoardVenueAddRequest request,
                                        UUID actorId, boolean canEditAny);

  BoardDtos.BoardVenueResponse patchVenue(UUID boardId, UUID boardVenueId,
                                          BoardDtos.BoardVenuePatchRequest request,
                                          UUID actorId, boolean canEditAny);

  void removeVenue(UUID boardId, UUID boardVenueId, UUID actorId, boolean canEditAny);

  // ─── Catalog projections (read-only) ──────────────────────────────────────

  /**
   * Live projection of every catalog venue on a board, ordered by board position (1:N).
   *
   * @param boardId the board whose venues to project; 404 when it does not exist
   * @param include comma-separated catalog sections to load — {@code assets}, {@code notes},
   *                {@code text}, {@code master}; {@code null}/blank loads all, unknown values are
   *                ignored
   */
  BoardDtos.BoardCatalogProjection projectBoardCatalog(UUID boardId, String include);

  /**
   * Live projection of one board venue onto its catalog records (1:1).
   *
   * @param boardId      the owning board; 404 when it does not exist
   * @param boardVenueId the board venue to project; 404 when it belongs to another board
   * @param include      comma-separated catalog sections to load — {@code assets}, {@code notes},
   *                     {@code text}, {@code master}; {@code null}/blank loads all, unknown values
   *                     are ignored
   */
  BoardDtos.CatalogVenueProjection projectVenueCatalog(UUID boardId, UUID boardVenueId,
                                                        String include);
}
