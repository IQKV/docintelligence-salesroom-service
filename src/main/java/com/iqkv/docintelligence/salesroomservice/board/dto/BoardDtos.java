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
}
