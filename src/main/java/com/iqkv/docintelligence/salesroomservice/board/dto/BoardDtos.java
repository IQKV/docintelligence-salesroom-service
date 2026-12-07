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

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;
import java.util.UUID;

/**
 * Request and response records for the board and board-venue surfaces.
 */
public final class BoardDtos {

  private BoardDtos() {
  }

  // ─── Board responses ──────────────────────────────────────────────────────

  /**
   * Full view of one {@code salesroom_boards} row.
   */
  public record BoardResponse(
      UUID id,
      String slug,
      String shareToken,
      String title,
      String status,
      String eventContext,
      String branding,
      String formFields,
      UUID selectedVenueId,
      UUID createdBy,
      Instant sharedAt,
      Instant approvedAt,
      Instant createdAt,
      Instant updatedAt) {
  }

  /**
   * Page of board rows.
   */
  public record BoardListResponse(List<BoardResponse> items, long totalElements) {
  }

  public record BoardCountResponse(String status, long total) {
  }

  // ─── Board write requests ─────────────────────────────────────────────────

  /**
   * Payload for {@code POST /boards} (create).
   */
  public record BoardCreateRequest(
      @NotBlank @Size(max = 255) String title,
      String eventContext,
      String branding,
      String formFields) {
  }

  /**
   * Partial-update payload. Only non-null fields are overwritten.
   */
  public record BoardPatchRequest(
      @Size(max = 255) String title,
      String eventContext,
      String branding,
      String formFields) {
  }

  // ─── BoardVenue responses ─────────────────────────────────────────────────

  /**
   * Full view of one {@code salesroom_board_venues} row.
   */
  public record BoardVenueResponse(
      UUID id,
      UUID boardId,
      UUID venueId,
      String venueSnapshot,
      String options,
      String media,
      String annotation,
      int position,
      Instant createdAt,
      Instant updatedAt) {
  }

  /**
   * Ordered list of board venues.
   */
  public record BoardVenueListResponse(List<BoardVenueResponse> items) {
  }

  public record BoardVenueCountResponse(UUID boardId, long total) {
  }

  // ─── BoardVenue write requests ────────────────────────────────────────────

  /**
   * Payload for {@code POST /boards/{boardId}/venues} (add venue to board).
   */
  public record BoardVenueAddRequest(
      UUID venueId,
      String options,
      String media,
      String annotation,
      Integer position) {
  }

  /**
   * Partial-update payload for a board venue.
   */
  public record BoardVenuePatchRequest(
      String options,
      String media,
      String annotation,
      Integer position) {
  }

  // ─── Catalog projections (read-only) ──────────────────────────────────────

  /**
   * Live, read-only projection of one board venue onto catalog records: the tenant
   * {@code Venue} it links to (1:1 via {@code venue_id}) and, opt-in, that venue's children
   * (assets, smart notes, text contents) and the platform {@code MasterVenue} it references
   * (1:1 via {@code venue.master_venue_id}).
   *
   * <p>Computed from the catalog tables at read time — nothing is snapshotted. {@code venue} is
   * {@code null} when the board venue carries no {@code venueId} or the referenced venue no longer
   * exists; the optional sections are {@code null} when not requested through {@code include}.
   */
  public record CatalogVenueProjection(
      UUID boardVenueId,
      UUID venueId,
      CatalogVenueSummary venue,
      MasterVenueSummary masterVenue,
      List<CatalogAssetSummary> assets,
      List<CatalogNoteSummary> notes,
      List<CatalogTextContentSummary> textContents) {
  }

  /**
   * Live projection of every catalog venue on a board, ordered by board position (1:N).
   */
  public record BoardCatalogProjection(UUID boardId, List<CatalogVenueProjection> items) {
  }

  /**
   * Tenant-facing subset of a catalog {@code venues} row. Embedding and curation-only fields
   * (confidence, source, raw metadata) are not exposed.
   */
  public record CatalogVenueSummary(
      UUID id,
      String name,
      String description,
      String address,
      String city,
      BigDecimal locationLat,
      BigDecimal locationLng,
      String visibility,
      UUID masterVenueId,
      UUID createdBy,
      Instant createdAt,
      Instant updatedAt) {
  }

  /**
   * Tenant-facing subset of a platform-owned {@code public.master_venue} row.
   */
  public record MasterVenueSummary(
      UUID id,
      String name,
      String address,
      String city,
      BigDecimal locationLat,
      BigDecimal locationLng,
      String primaryPhotoUrl,
      Instant createdAt,
      Instant updatedAt) {
  }

  /**
   * Tenant-facing subset of a {@code venue_assets} row. The storage key is not exposed.
   */
  public record CatalogAssetSummary(
      UUID id,
      String assetType,
      String photoCategory,
      String label,
      String contentType,
      Long sizeBytes,
      String status,
      Integer displayOrder,
      Instant createdAt) {
  }

  /**
   * Tenant-facing subset of a {@code venue_smart_notes} row. HTML {@code content} must be
   * sanitised by the consumer before rendering.
   */
  public record CatalogNoteSummary(
      UUID id,
      String title,
      String content,
      String color,
      List<String> tags,
      boolean pinned,
      int sortOrder,
      Instant createdAt,
      Instant updatedAt) {
  }

  /**
   * Tenant-facing subset of a {@code venue_text_contents} row. The embedding is not exposed.
   */
  public record CatalogTextContentSummary(
      UUID id,
      String label,
      String content,
      Instant createdAt,
      Instant updatedAt) {
  }
}
