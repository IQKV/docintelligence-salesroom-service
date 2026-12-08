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

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.when;

import java.time.Instant;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import com.iqkv.docintelligence.salesroomservice.board.dto.BoardDtos;
import com.iqkv.docintelligence.venue.MasterVenue;
import com.iqkv.docintelligence.venue.MasterVenueMapper;
import com.iqkv.docintelligence.venue.Venue;
import com.iqkv.docintelligence.venue.VenueAsset;
import com.iqkv.docintelligence.venue.VenueAssetMapper;
import com.iqkv.docintelligence.venue.VenueMapper;
import com.iqkv.docintelligence.venue.VenueSmartNote;
import com.iqkv.docintelligence.venue.VenueSmartNoteMapper;
import com.iqkv.docintelligence.venue.VenueTextContent;
import com.iqkv.docintelligence.venue.VenueTextContentMapper;
import com.iqkv.foundation.entitlement.plan.PlanQuotaGuard;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

/**
 * Unit tests for the read-only catalog projections on {@link BoardServiceImpl}.
 */
@ExtendWith(MockitoExtension.class)
class BoardCatalogProjectionServiceTest {

  @Mock
  private BoardMapper boardMapper;

  @Mock
  private BoardVenueMapper boardVenueMapper;

  @Mock
  private VenueMapper venueMapper;

  @Mock
  private VenueAssetMapper venueAssetMapper;

  @Mock
  private VenueSmartNoteMapper venueSmartNoteMapper;

  @Mock
  private VenueTextContentMapper venueTextContentMapper;

  @Mock
  private MasterVenueMapper masterVenueMapper;

  @Mock
  private PlanQuotaGuard planQuotaGuard;

  private BoardServiceImpl service;

  private UUID boardId;
  private UUID boardVenueId;
  private UUID venueId;

  @BeforeEach
  void setUp() {
    service = new BoardServiceImpl(boardMapper, boardVenueMapper, venueMapper, venueAssetMapper,
        venueSmartNoteMapper, venueTextContentMapper, masterVenueMapper, planQuotaGuard);
    boardId = UUID.randomUUID();
    boardVenueId = UUID.randomUUID();
    venueId = UUID.randomUUID();
  }

  @Test
  @DisplayName("One-to-one projection loads venue, children and master by default")
  void projectVenueCatalogLoadsEverySectionByDefault() {
    // Arrange
    final var masterVenueId = UUID.randomUUID();
    when(boardVenueMapper.findByBoardIdAndId(boardId, boardVenueId))
        .thenReturn(Optional.of(boardVenue(boardVenueId, venueId)));
    when(venueMapper.findById(venueId)).thenReturn(Optional.of(venue(venueId, masterVenueId)));
    when(masterVenueMapper.findById(masterVenueId)).thenReturn(Optional.of(masterVenue(masterVenueId)));
    when(venueAssetMapper.findByVenueId(venueId)).thenReturn(List.of(asset(venueId)));
    when(venueSmartNoteMapper.findByVenueId(venueId, "ASC", null)).thenReturn(List.of(note(venueId)));
    when(venueTextContentMapper.findByVenueId(venueId)).thenReturn(List.of(textContent(venueId)));

    // Act
    final var projection = service.projectVenueCatalog(boardId, boardVenueId, null);

    // Assert
    assertThat(projection.boardVenueId()).isEqualTo(boardVenueId);
    assertThat(projection.venueId()).isEqualTo(venueId);
    assertThat(projection.venue().id()).isEqualTo(venueId);
    assertThat(projection.venue().name()).isEqualTo("Grand Hall");
    assertThat(projection.masterVenue().id()).isEqualTo(masterVenueId);
    assertThat(projection.assets()).hasSize(1);
    assertThat(projection.notes()).hasSize(1);
    assertThat(projection.textContents()).hasSize(1);
  }

  @Test
  @DisplayName("include selects one section and leaves the others null")
  void projectVenueCatalogHonoursInclude() {
    // Arrange
    when(boardVenueMapper.findByBoardIdAndId(boardId, boardVenueId))
        .thenReturn(Optional.of(boardVenue(boardVenueId, venueId)));
    when(venueMapper.findById(venueId))
        .thenReturn(Optional.of(venue(venueId, UUID.randomUUID())));
    when(venueAssetMapper.findByVenueId(venueId)).thenReturn(List.of(asset(venueId)));

    // Act
    final var projection = service.projectVenueCatalog(boardId, boardVenueId, "assets");

    // Assert
    assertThat(projection.assets()).hasSize(1);
    assertThat(projection.notes()).isNull();
    assertThat(projection.textContents()).isNull();
    assertThat(projection.masterVenue()).isNull();
  }

  @Test
  @DisplayName("Unknown include values are ignored and load no sections")
  void projectVenueCatalogIgnoresUnknownInclude() {
    // Arrange
    when(boardVenueMapper.findByBoardIdAndId(boardId, boardVenueId))
        .thenReturn(Optional.of(boardVenue(boardVenueId, venueId)));
    when(venueMapper.findById(venueId))
        .thenReturn(Optional.of(venue(venueId, UUID.randomUUID())));

    // Act
    final var projection = service.projectVenueCatalog(boardId, boardVenueId, "bogus");

    // Assert
    assertThat(projection.venue()).isNotNull();
    assertThat(projection.assets()).isNull();
    assertThat(projection.notes()).isNull();
    assertThat(projection.textContents()).isNull();
    assertThat(projection.masterVenue()).isNull();
  }

  @Test
  @DisplayName("A board venue with no linked venue projects null sections")
  void projectVenueCatalogHandlesMissingVenueLink() {
    // Arrange
    when(boardVenueMapper.findByBoardIdAndId(boardId, boardVenueId))
        .thenReturn(Optional.of(boardVenue(boardVenueId, null)));

    // Act
    final var projection = service.projectVenueCatalog(boardId, boardVenueId, null);

    // Assert
    assertThat(projection.boardVenueId()).isEqualTo(boardVenueId);
    assertThat(projection.venueId()).isNull();
    assertThat(projection.venue()).isNull();
  }

  @Test
  @DisplayName("A dangling venue link keeps the id but projects a null venue")
  void projectVenueCatalogHandlesDanglingLink() {
    // Arrange
    when(boardVenueMapper.findByBoardIdAndId(boardId, boardVenueId))
        .thenReturn(Optional.of(boardVenue(boardVenueId, venueId)));
    when(venueMapper.findById(venueId)).thenReturn(Optional.empty());

    // Act
    final var projection = service.projectVenueCatalog(boardId, boardVenueId, null);

    // Assert
    assertThat(projection.venueId()).isEqualTo(venueId);
    assertThat(projection.venue()).isNull();
    assertThat(projection.assets()).isNull();
  }

  @Test
  @DisplayName("One-to-many projection keeps board order and projects every venue")
  void projectBoardCatalogProjectsEveryVenueInOrder() {
    // Arrange
    final var secondVenueId = UUID.randomUUID();
    when(boardMapper.findById(boardId)).thenReturn(Optional.of(board(boardId)));
    when(boardVenueMapper.findByBoardId(boardId)).thenReturn(List.of(
        boardVenue(boardVenueId, venueId),
        boardVenue(UUID.randomUUID(), secondVenueId)));
    when(venueMapper.findById(venueId)).thenReturn(Optional.of(venue(venueId, null)));
    when(venueMapper.findById(secondVenueId)).thenReturn(Optional.of(venue(secondVenueId, null)));
    when(venueAssetMapper.findByVenueId(venueId)).thenReturn(List.of());
    when(venueAssetMapper.findByVenueId(secondVenueId)).thenReturn(List.of());
    when(venueSmartNoteMapper.findByVenueId(venueId, "ASC", null)).thenReturn(List.of());
    when(venueSmartNoteMapper.findByVenueId(secondVenueId, "ASC", null)).thenReturn(List.of());
    when(venueTextContentMapper.findByVenueId(venueId)).thenReturn(List.of());
    when(venueTextContentMapper.findByVenueId(secondVenueId)).thenReturn(List.of());

    // Act
    final var projection = service.projectBoardCatalog(boardId, null);

    // Assert
    assertThat(projection.boardId()).isEqualTo(boardId);
    assertThat(projection.items())
        .extracting(BoardDtos.CatalogVenueProjection::venueId)
        .containsExactly(venueId, secondVenueId);
  }

  @Test
  @DisplayName("One-to-many projection rejects a missing board with 404")
  void projectBoardCatalogRejectsMissingBoard() {
    // Arrange
    when(boardMapper.findById(boardId)).thenReturn(Optional.empty());

    // Act + Assert
    assertThatThrownBy(() -> service.projectBoardCatalog(boardId, null))
        .isInstanceOf(BoardNotFoundException.class);
  }

  @Test
  @DisplayName("One-to-one projection rejects a foreign board venue with 404")
  void projectVenueCatalogRejectsForeignBoardVenue() {
    // Arrange
    when(boardVenueMapper.findByBoardIdAndId(boardId, boardVenueId)).thenReturn(Optional.empty());

    // Act + Assert
    assertThatThrownBy(() -> service.projectVenueCatalog(boardId, boardVenueId, null))
        .isInstanceOf(BoardVenueNotFoundException.class);
  }

  private static Board board(final UUID id) {
    final var board = new Board();
    board.setId(id);
    board.setStatus("DRAFT");
    board.setCreatedBy(UUID.randomUUID());
    return board;
  }

  private static BoardVenue boardVenue(final UUID id, final UUID venueId) {
    final var boardVenue = new BoardVenue();
    boardVenue.setId(id);
    boardVenue.setVenueId(venueId);
    return boardVenue;
  }

  private static Venue venue(final UUID id, final UUID masterVenueId) {
    final var venue = new Venue();
    venue.setId(id);
    venue.setName("Grand Hall");
    venue.setVisibility(Venue.VISIBILITY_PUBLIC);
    venue.setMasterVenueId(masterVenueId);
    venue.setCreatedAt(Instant.parse("2026-01-01T00:00:00Z"));
    venue.setUpdatedAt(Instant.parse("2026-01-02T00:00:00Z"));
    return venue;
  }

  private static MasterVenue masterVenue(final UUID id) {
    final var master = new MasterVenue();
    master.setId(id);
    master.setName("Grand Hall (master)");
    return master;
  }

  private static VenueAsset asset(final UUID venueId) {
    final var asset = new VenueAsset();
    asset.setId(UUID.randomUUID());
    asset.setVenueId(venueId);
    asset.setAssetType("PHOTO");
    return asset;
  }

  private static VenueSmartNote note(final UUID venueId) {
    final var note = new VenueSmartNote();
    note.setId(UUID.randomUUID());
    note.setVenueId(venueId);
    note.setTitle("Setup");
    return note;
  }

  private static VenueTextContent textContent(final UUID venueId) {
    final var text = new VenueTextContent();
    text.setId(UUID.randomUUID());
    text.setVenueId(venueId);
    text.setLabel("menu.pdf");
    return text;
  }
}
