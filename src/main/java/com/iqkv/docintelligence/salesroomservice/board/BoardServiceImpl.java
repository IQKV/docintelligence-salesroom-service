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

import java.util.HashSet;
import java.util.Set;
import java.util.UUID;

import com.iqkv.docintelligence.salesroomservice.board.dto.BoardDtoMapper;
import com.iqkv.docintelligence.salesroomservice.board.dto.BoardDtos;
import com.iqkv.docintelligence.salesroomservice.infrastructure.usage.SalesroomMetricKeys;
import com.iqkv.docintelligence.salesroomservice.shared.exception.BadRequestException;
import com.iqkv.docintelligence.venue.MasterVenueMapper;
import com.iqkv.docintelligence.venue.VenueAssetMapper;
import com.iqkv.docintelligence.venue.VenueMapper;
import com.iqkv.docintelligence.venue.VenueSmartNoteMapper;
import com.iqkv.docintelligence.venue.VenueTextContentMapper;
import com.iqkv.foundation.entitlement.plan.PlanQuotaGuard;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * Use cases over {@code salesroom_boards} and {@code salesroom_board_venues}, backed by
 * {@link BoardMapper} and {@link BoardVenueMapper}.
 *
 * <p>Ownership: only the board's creator may mutate a board, with a TENANT_OWNER / ADMIN
 * override. Lifecycle: APPROVED and ARCHIVED boards are immutable — their approval snapshot
 * would otherwise diverge from the live data.
 */
@Service
@Transactional
public class BoardServiceImpl implements BoardService {

  private static final int MAX_PAGE_SIZE = 100;

  /**
   * Catalog sections a projection may load; {@code include} values outside this set are ignored.
   */
  private static final Set<String> PROJECTABLE_SECTIONS =
      Set.of("assets", "notes", "text", "master");

  private final BoardMapper boardMapper;
  private final BoardVenueMapper boardVenueMapper;
  private final VenueMapper venueMapper;
  private final VenueAssetMapper venueAssetMapper;
  private final VenueSmartNoteMapper venueSmartNoteMapper;
  private final VenueTextContentMapper venueTextContentMapper;
  private final MasterVenueMapper masterVenueMapper;
  private final PlanQuotaGuard planQuotaGuard;

  public BoardServiceImpl(final BoardMapper boardMapper, final BoardVenueMapper boardVenueMapper,
                          final VenueMapper venueMapper, final VenueAssetMapper venueAssetMapper,
                          final VenueSmartNoteMapper venueSmartNoteMapper,
                          final VenueTextContentMapper venueTextContentMapper,
                          final MasterVenueMapper masterVenueMapper,
                          final PlanQuotaGuard planQuotaGuard) {
    this.boardMapper = boardMapper;
    this.boardVenueMapper = boardVenueMapper;
    this.venueMapper = venueMapper;
    this.venueAssetMapper = venueAssetMapper;
    this.venueSmartNoteMapper = venueSmartNoteMapper;
    this.venueTextContentMapper = venueTextContentMapper;
    this.masterVenueMapper = masterVenueMapper;
    this.planQuotaGuard = planQuotaGuard;
  }

  @Override
  @Transactional(readOnly = true)
  public BoardDtos.BoardListResponse listByPlanner(final UUID createdBy, final String status,
                                                   int limit, final int offset) {
    limit = Math.min(Math.max(limit, 1), MAX_PAGE_SIZE);
    final var items = boardMapper.findByCreatedBy(createdBy, status, limit, offset);
    final long total = boardMapper.countByCreatedBy(createdBy, status);
    return new BoardDtos.BoardListResponse(
        items.stream().map(BoardDtoMapper::toResponse).toList(), total);
  }

  @Override
  @Transactional(readOnly = true)
  public BoardDtos.BoardListResponse listByTenant(final String status, int limit, final int offset) {
    limit = Math.min(Math.max(limit, 1), MAX_PAGE_SIZE);
    final var items = boardMapper.findAll(status, limit, offset);
    final long total = boardMapper.countByStatus(status);
    return new BoardDtos.BoardListResponse(
        items.stream().map(BoardDtoMapper::toResponse).toList(), total);
  }

  @Override
  @Transactional(readOnly = true)
  public BoardDtos.BoardListResponse listByVenue(final UUID venueId, final String status,
                                                 int limit, final int offset) {
    limit = Math.min(Math.max(limit, 1), MAX_PAGE_SIZE);
    final var items = boardMapper.findByVenueId(venueId, status, limit, offset);
    final long total = boardMapper.countByVenueId(venueId, status);
    return new BoardDtos.BoardListResponse(
        items.stream().map(BoardDtoMapper::toResponse).toList(), total);
  }

  @Override
  @Transactional(readOnly = true)
  public BoardDtos.BoardCountResponse countByTenant(final String status) {
    return new BoardDtos.BoardCountResponse(status, boardMapper.countByStatus(status));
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
                                        final UUID createdBy,
                                        final String planCode) {
    // Fail fast when the tenant is already at its plan's board cap.
    planQuotaGuard.require(planCode, SalesroomMetricKeys.SALESROOM_BOARDS,
        boardMapper.countByStatus(null), 1);
    final Board board = BoardDtoMapper.toEntity(request, createdBy);
    boardMapper.insert(board);
    return BoardDtoMapper.toResponse(requireBoard(board.getId()));
  }

  @Override
  public BoardDtos.BoardResponse patch(final UUID id, final BoardDtos.BoardPatchRequest request,
                                       final UUID actorId, final boolean canEditAny) {
    final Board board = requireOwnedBoard(id, actorId, canEditAny);
    requireMutable(board);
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
  public void delete(final UUID id, final UUID actorId, final boolean canEditAny) {
    requireOwnedBoard(id, actorId, canEditAny);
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
  public BoardDtos.BoardVenueCountResponse countVenues(final UUID boardId) {
    requireBoard(boardId);
    return new BoardDtos.BoardVenueCountResponse(boardId, boardVenueMapper.countByBoardId(boardId));
  }

  @Override
  @Transactional(readOnly = true)
  public BoardDtos.BoardVenueResponse getVenue(final UUID boardId, final UUID boardVenueId) {
    return BoardDtoMapper.toVenueResponse(requireBoardVenue(boardId, boardVenueId));
  }

  @Override
  public BoardDtos.BoardVenueResponse addVenue(final UUID boardId,
                                               final BoardDtos.BoardVenueAddRequest request,
                                               final UUID actorId, final boolean canEditAny) {
    final Board board = requireOwnedBoard(boardId, actorId, canEditAny);
    requireMutable(board);
    final BoardVenue bv = BoardDtoMapper.toVenueEntity(request, boardId);
    boardVenueMapper.insert(bv);
    return BoardDtoMapper.toVenueResponse(requireBoardVenue(boardId, bv.getId()));
  }

  @Override
  public BoardDtos.BoardVenueResponse patchVenue(final UUID boardId, final UUID boardVenueId,
                                                  final BoardDtos.BoardVenuePatchRequest request,
                                                  final UUID actorId, final boolean canEditAny) {
    final Board board = requireOwnedBoard(boardId, actorId, canEditAny);
    requireMutable(board);
    requireBoardVenue(boardId, boardVenueId);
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
    return BoardDtoMapper.toVenueResponse(requireBoardVenue(boardId, boardVenueId));
  }

  @Override
  public void removeVenue(final UUID boardId, final UUID boardVenueId,
                           final UUID actorId, final boolean canEditAny) {
    final Board board = requireOwnedBoard(boardId, actorId, canEditAny);
    requireMutable(board);
    requireBoardVenue(boardId, boardVenueId);
    boardVenueMapper.deleteById(boardVenueId);
  }

  // ─── Catalog projections (read-only) ──────────────────────────────────────

  @Override
  @Transactional(readOnly = true)
  public BoardDtos.BoardCatalogProjection projectBoardCatalog(final UUID boardId,
                                                              final String include) {
    requireBoard(boardId);
    final Set<String> sections = parseInclude(include);
    // N+1: one catalog read per venue; boards hold few venues (bounded by MAX_PAGE_SIZE usage).
    final var items = boardVenueMapper.findByBoardId(boardId).stream()
        .map(bv -> projectVenue(bv, sections))
        .toList();
    return new BoardDtos.BoardCatalogProjection(boardId, items);
  }

  @Override
  @Transactional(readOnly = true)
  public BoardDtos.CatalogVenueProjection projectVenueCatalog(final UUID boardId,
                                                              final UUID boardVenueId,
                                                              final String include) {
    return projectVenue(requireBoardVenue(boardId, boardVenueId), parseInclude(include));
  }

  private BoardDtos.CatalogVenueProjection projectVenue(final BoardVenue bv,
                                                        final Set<String> sections) {
    final UUID venueId = bv.getVenueId();
    if (venueId == null) {
      return new BoardDtos.CatalogVenueProjection(bv.getId(), null, null, null, null, null, null);
    }
    final var venue = venueMapper.findById(venueId).orElse(null);
    if (venue == null) {
      return new BoardDtos.CatalogVenueProjection(bv.getId(), venueId, null, null, null, null, null);
    }
    final var masterVenue = sections.contains("master") && venue.getMasterVenueId() != null
        ? masterVenueMapper.findById(venue.getMasterVenueId())
            .map(BoardDtoMapper::toMasterVenueSummary).orElse(null)
        : null;
    final var assets = sections.contains("assets")
        ? venueAssetMapper.findByVenueId(venueId).stream()
            .map(BoardDtoMapper::toAssetSummary).toList()
        : null;
    final var notes = sections.contains("notes")
        ? venueSmartNoteMapper.findByVenueId(venueId, "ASC", null).stream()
            .map(BoardDtoMapper::toNoteSummary).toList()
        : null;
    final var textContents = sections.contains("text")
        ? venueTextContentMapper.findByVenueId(venueId).stream()
            .map(BoardDtoMapper::toTextContentSummary).toList()
        : null;
    return new BoardDtos.CatalogVenueProjection(
        bv.getId(), venueId, BoardDtoMapper.toVenueSummary(venue),
        masterVenue, assets, notes, textContents);
  }

  /** Null/blank loads every section; unknown values are ignored. */
  private static Set<String> parseInclude(final String include) {
    if (include == null || include.isBlank()) {
      return PROJECTABLE_SECTIONS;
    }
    final Set<String> requested = new HashSet<>();
    for (final String value : include.split(",")) {
      final String section = value.trim().toLowerCase();
      if (PROJECTABLE_SECTIONS.contains(section)) {
        requested.add(section);
      }
    }
    return requested;
  }

  private Board requireBoard(final UUID id) {
    return boardMapper.findById(id).orElseThrow(() -> new BoardNotFoundException(id));
  }

  /** Loads the board and enforces creator ownership, unless the caller holds the override. */
  private Board requireOwnedBoard(final UUID id, final UUID actorId, final boolean canEditAny) {
    final Board board = requireBoard(id);
    if (!canEditAny && !board.getCreatedBy().equals(actorId)) {
      throw new AccessDeniedException("Only the board creator may modify this board.");
    }
    return board;
  }

  /** Approved and archived boards are frozen — their approval snapshot must stay valid. */
  private void requireMutable(final Board board) {
    if ("APPROVED".equals(board.getStatus()) || "ARCHIVED".equals(board.getStatus())) {
      throw new BadRequestException(
          "Board " + board.getId() + " is " + board.getStatus() + " and cannot be modified.");
    }
  }

  private BoardVenue requireBoardVenue(final UUID boardId, final UUID id) {
    return boardVenueMapper.findByBoardIdAndId(boardId, id)
        .orElseThrow(() -> new BoardVenueNotFoundException(id));
  }
}
