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

package com.iqkv.docintelligence.salesroomservice.board.dto;

import java.util.UUID;

import com.iqkv.docintelligence.salesroomservice.board.Board;
import com.iqkv.docintelligence.salesroomservice.board.BoardVenue;
import com.iqkv.docintelligence.venue.MasterVenue;
import com.iqkv.docintelligence.venue.Venue;
import com.iqkv.docintelligence.venue.VenueAsset;
import com.iqkv.docintelligence.venue.VenueSmartNote;
import com.iqkv.docintelligence.venue.VenueTextContent;

/**
 * Static translation between {@link Board}/{@link BoardVenue} rows and {@link BoardDtos} records.
 * No Spring bean — stateless conversion only.
 */
public final class BoardDtoMapper {

  private BoardDtoMapper() {
  }

  public static BoardDtos.BoardResponse toResponse(final Board board) {
    return new BoardDtos.BoardResponse(
        board.getId(),
        board.getSlug(),
        board.getShareToken(),
        board.getTitle(),
        board.getStatus(),
        board.getEventContext(),
        board.getBranding(),
        board.getFormFields(),
        board.getSelectedVenueId(),
        board.getCreatedBy(),
        board.getSharedAt(),
        board.getApprovedAt(),
        board.getCreatedAt(),
        board.getUpdatedAt());
  }

  public static Board toEntity(final BoardDtos.BoardCreateRequest request, final UUID createdBy) {
    final Board board = new Board();
    board.setId(UUID.randomUUID());
    board.setSlug(generateSlug());
    board.setTitle(request.title());
    board.setStatus("DRAFT");
    board.setEventContext(request.eventContext() != null ? request.eventContext() : "{}");
    board.setBranding(request.branding() != null ? request.branding() : "{}");
    board.setFormFields(request.formFields() != null ? request.formFields() : "[]");
    board.setCreatedBy(createdBy);
    return board;
  }

  public static BoardDtos.BoardVenueResponse toVenueResponse(final BoardVenue bv) {
    return new BoardDtos.BoardVenueResponse(
        bv.getId(),
        bv.getBoardId(),
        bv.getVenueId(),
        bv.getVenueSnapshot(),
        bv.getOptions(),
        bv.getMedia(),
        bv.getAnnotation(),
        bv.getPosition(),
        bv.getCreatedAt(),
        bv.getUpdatedAt());
  }

  public static BoardVenue toVenueEntity(final BoardDtos.BoardVenueAddRequest request,
                                         final UUID boardId) {
    final BoardVenue bv = new BoardVenue();
    bv.setId(UUID.randomUUID());
    bv.setBoardId(boardId);
    bv.setVenueId(request.venueId());
    bv.setOptions(request.options() != null ? request.options() : "[]");
    bv.setMedia(request.media() != null ? request.media() : "[]");
    bv.setAnnotation(request.annotation());
    bv.setPosition(request.position() != null ? request.position() : 0);
    return bv;
  }

  // ─── Catalog projection summaries ─────────────────────────────────────────

  public static BoardDtos.CatalogVenueSummary toVenueSummary(final Venue venue) {
    return new BoardDtos.CatalogVenueSummary(
        venue.getId(),
        venue.getName(),
        venue.getDescription(),
        venue.getAddress(),
        venue.getCity(),
        venue.getLocationLat(),
        venue.getLocationLng(),
        venue.getVisibility(),
        venue.getMasterVenueId(),
        venue.getCreatedBy(),
        venue.getCreatedAt(),
        venue.getUpdatedAt());
  }

  public static BoardDtos.MasterVenueSummary toMasterVenueSummary(final MasterVenue master) {
    return new BoardDtos.MasterVenueSummary(
        master.getId(),
        master.getName(),
        master.getAddress(),
        master.getCity(),
        master.getLocationLat(),
        master.getLocationLng(),
        master.getPrimaryPhotoUrl(),
        master.getCreatedAt(),
        master.getUpdatedAt());
  }

  public static BoardDtos.CatalogAssetSummary toAssetSummary(final VenueAsset asset) {
    return new BoardDtos.CatalogAssetSummary(
        asset.getId(),
        asset.getAssetType(),
        asset.getPhotoCategory(),
        asset.getLabel(),
        asset.getContentType(),
        asset.getSizeBytes(),
        asset.getStatus(),
        asset.getDisplayOrder(),
        asset.getCreatedAt());
  }

  public static BoardDtos.CatalogNoteSummary toNoteSummary(final VenueSmartNote note) {
    return new BoardDtos.CatalogNoteSummary(
        note.getId(),
        note.getTitle(),
        note.getContent(),
        note.getColor(),
        note.getTags(),
        note.isPinned(),
        note.getSortOrder(),
        note.getCreatedAt(),
        note.getUpdatedAt());
  }

  public static BoardDtos.CatalogTextContentSummary toTextContentSummary(
      final VenueTextContent textContent) {
    return new BoardDtos.CatalogTextContentSummary(
        textContent.getId(),
        textContent.getLabel(),
        textContent.getContent(),
        textContent.getCreatedAt(),
        textContent.getUpdatedAt());
  }

  /**
   * Generates a URL-safe slug. shortcut: uses random UUID hex; switch to NanoID when available.
   */
  private static String generateSlug() {
    return UUID.randomUUID().toString().replace("-", "").substring(0, 12);
  }
}
