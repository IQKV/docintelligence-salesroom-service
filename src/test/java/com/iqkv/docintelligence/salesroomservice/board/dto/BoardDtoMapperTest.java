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

import static org.assertj.core.api.Assertions.assertThat;

import java.time.Instant;
import java.util.UUID;

import com.iqkv.docintelligence.salesroomservice.board.Board;
import com.iqkv.docintelligence.salesroomservice.board.BoardVenue;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

/**
 * Happy-path tests for {@link BoardDtoMapper}.
 */
class BoardDtoMapperTest {

  @Test
  @DisplayName("toResponse copies every board field")
  void shouldMapBoardToResponse() {
    // Arrange
    final var board = new Board();
    board.setId(UUID.randomUUID());
    board.setSlug("abcdef123456");
    board.setShareToken("share-token");
    board.setTitle("Annual kickoff");
    board.setStatus("DRAFT");
    board.setEventContext("{\"city\":\"Sofia\"}");
    board.setBranding("{\"logo\":\"x\"}");
    board.setFormFields("[{\"key\":\"budget\"}]");
    board.setSelectedVenueId(UUID.randomUUID());
    board.setCreatedBy(UUID.randomUUID());
    board.setSharedAt(Instant.parse("2026-01-02T00:00:00Z"));
    board.setApprovedAt(Instant.parse("2026-01-03T00:00:00Z"));
    board.setCreatedAt(Instant.parse("2026-01-01T00:00:00Z"));
    board.setUpdatedAt(Instant.parse("2026-01-04T00:00:00Z"));

    // Act
    final var response = BoardDtoMapper.toResponse(board);

    // Assert
    assertThat(response.id()).isEqualTo(board.getId());
    assertThat(response.slug()).isEqualTo("abcdef123456");
    assertThat(response.shareToken()).isEqualTo("share-token");
    assertThat(response.title()).isEqualTo("Annual kickoff");
    assertThat(response.status()).isEqualTo("DRAFT");
    assertThat(response.eventContext()).isEqualTo("{\"city\":\"Sofia\"}");
    assertThat(response.branding()).isEqualTo("{\"logo\":\"x\"}");
    assertThat(response.formFields()).isEqualTo("[{\"key\":\"budget\"}]");
    assertThat(response.selectedVenueId()).isEqualTo(board.getSelectedVenueId());
    assertThat(response.createdBy()).isEqualTo(board.getCreatedBy());
    assertThat(response.sharedAt()).isEqualTo(board.getSharedAt());
    assertThat(response.approvedAt()).isEqualTo(board.getApprovedAt());
    assertThat(response.createdAt()).isEqualTo(board.getCreatedAt());
    assertThat(response.updatedAt()).isEqualTo(board.getUpdatedAt());
  }

  @Test
  @DisplayName("toEntity creates a draft board and fills JSON defaults")
  void shouldMapCreateRequestToEntityWithDefaults() {
    // Arrange
    final var createdBy = UUID.randomUUID();
    final var request = new BoardDtos.BoardCreateRequest("Annual kickoff", null, null, null);

    // Act
    final var board = BoardDtoMapper.toEntity(request, createdBy);

    // Assert
    assertThat(board.getId()).isNotNull();
    assertThat(board.getSlug()).hasSize(12);
    assertThat(board.getTitle()).isEqualTo("Annual kickoff");
    assertThat(board.getStatus()).isEqualTo("DRAFT");
    assertThat(board.getEventContext()).isEqualTo("{}");
    assertThat(board.getBranding()).isEqualTo("{}");
    assertThat(board.getFormFields()).isEqualTo("[]");
    assertThat(board.getCreatedBy()).isEqualTo(createdBy);
  }

  @Test
  @DisplayName("toEntity keeps provided JSON values")
  void shouldMapCreateRequestToEntityWithValues() {
    // Arrange
    final var request = new BoardDtos.BoardCreateRequest(
        "Gala", "{\"city\":\"Sofia\"}", "{\"logo\":\"x\"}", "[{\"key\":\"budget\"}]");

    // Act
    final var board = BoardDtoMapper.toEntity(request, UUID.randomUUID());

    // Assert
    assertThat(board.getEventContext()).isEqualTo("{\"city\":\"Sofia\"}");
    assertThat(board.getBranding()).isEqualTo("{\"logo\":\"x\"}");
    assertThat(board.getFormFields()).isEqualTo("[{\"key\":\"budget\"}]");
  }

  @Test
  @DisplayName("toVenueResponse copies every board venue field")
  void shouldMapBoardVenueToResponse() {
    // Arrange
    final var bv = new BoardVenue();
    bv.setId(UUID.randomUUID());
    bv.setBoardId(UUID.randomUUID());
    bv.setVenueId(UUID.randomUUID());
    bv.setVenueSnapshot("{\"name\":\"Grand Hall\"}");
    bv.setOptions("[{\"label\":\"Buffet\"}]");
    bv.setMedia("[{\"key\":\"photo\"}]");
    bv.setAnnotation("Great acoustics");
    bv.setPosition(3);
    bv.setCreatedAt(Instant.parse("2026-01-01T00:00:00Z"));
    bv.setUpdatedAt(Instant.parse("2026-01-02T00:00:00Z"));

    // Act
    final var response = BoardDtoMapper.toVenueResponse(bv);

    // Assert
    assertThat(response.id()).isEqualTo(bv.getId());
    assertThat(response.boardId()).isEqualTo(bv.getBoardId());
    assertThat(response.venueId()).isEqualTo(bv.getVenueId());
    assertThat(response.venueSnapshot()).isEqualTo("{\"name\":\"Grand Hall\"}");
    assertThat(response.options()).isEqualTo("[{\"label\":\"Buffet\"}]");
    assertThat(response.media()).isEqualTo("[{\"key\":\"photo\"}]");
    assertThat(response.annotation()).isEqualTo("Great acoustics");
    assertThat(response.position()).isEqualTo(3);
    assertThat(response.createdAt()).isEqualTo(bv.getCreatedAt());
    assertThat(response.updatedAt()).isEqualTo(bv.getUpdatedAt());
  }

  @Test
  @DisplayName("toVenueEntity fills JSON and position defaults")
  void shouldMapAddRequestToVenueEntityWithDefaults() {
    // Arrange
    final var boardId = UUID.randomUUID();
    final var venueId = UUID.randomUUID();
    final var request = new BoardDtos.BoardVenueAddRequest(venueId, null, null, null, null);

    // Act
    final var bv = BoardDtoMapper.toVenueEntity(request, boardId);

    // Assert
    assertThat(bv.getId()).isNotNull();
    assertThat(bv.getBoardId()).isEqualTo(boardId);
    assertThat(bv.getVenueId()).isEqualTo(venueId);
    assertThat(bv.getOptions()).isEqualTo("[]");
    assertThat(bv.getMedia()).isEqualTo("[]");
    assertThat(bv.getAnnotation()).isNull();
    assertThat(bv.getPosition()).isZero();
  }

  @Test
  @DisplayName("toVenueEntity keeps provided optional values")
  void shouldMapAddRequestToVenueEntityWithValues() {
    // Arrange
    final var request = new BoardDtos.BoardVenueAddRequest(
        UUID.randomUUID(), "[{\"label\":\"Buffet\"}]", "[{\"key\":\"photo\"}]", "note", 2);

    // Act
    final var bv = BoardDtoMapper.toVenueEntity(request, UUID.randomUUID());

    // Assert
    assertThat(bv.getOptions()).isEqualTo("[{\"label\":\"Buffet\"}]");
    assertThat(bv.getMedia()).isEqualTo("[{\"key\":\"photo\"}]");
    assertThat(bv.getAnnotation()).isEqualTo("note");
    assertThat(bv.getPosition()).isEqualTo(2);
  }
}
