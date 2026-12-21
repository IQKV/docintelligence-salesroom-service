package com.iqkv.docintelligence.salesroomservice.selection.dto;

import static org.assertj.core.api.Assertions.assertThat;

import java.time.Instant;
import java.util.UUID;

import com.iqkv.docintelligence.salesroomservice.selection.Selection;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

/**
 * Happy-path tests for {@link SelectionDtoMapper}.
 */
class SelectionDtoMapperTest {

  @Test
  @DisplayName("toResponse copies every selection field")
  void shouldMapSelectionToResponse() {
    // Arrange
    final var selection = new Selection();
    selection.setId(UUID.randomUUID());
    selection.setBoardId(UUID.randomUUID());
    selection.setBoardVenueId(UUID.randomUUID());
    selection.setParticipantId(UUID.randomUUID());
    selection.setState("FAVOURITE");
    selection.setCreatedAt(Instant.parse("2026-01-01T00:00:00Z"));
    selection.setUpdatedAt(Instant.parse("2026-01-02T00:00:00Z"));

    // Act
    final var response = SelectionDtoMapper.toResponse(selection);

    // Assert
    assertThat(response.id()).isEqualTo(selection.getId());
    assertThat(response.boardId()).isEqualTo(selection.getBoardId());
    assertThat(response.boardVenueId()).isEqualTo(selection.getBoardVenueId());
    assertThat(response.participantId()).isEqualTo(selection.getParticipantId());
    assertThat(response.state()).isEqualTo("FAVOURITE");
    assertThat(response.createdAt()).isEqualTo(selection.getCreatedAt());
    assertThat(response.updatedAt()).isEqualTo(selection.getUpdatedAt());
  }

  @Test
  @DisplayName("toEntity assigns an id and copies the upsert state")
  void shouldMapUpsertRequestToEntity() {
    // Arrange
    final var boardId = UUID.randomUUID();
    final var boardVenueId = UUID.randomUUID();
    final var participantId = UUID.randomUUID();
    final var request = new SelectionDtos.SelectionUpsertRequest(
        boardVenueId, participantId, "CHOSEN");

    // Act
    final var selection = SelectionDtoMapper.toEntity(boardId, request);

    // Assert
    assertThat(selection.getId()).isNotNull();
    assertThat(selection.getBoardId()).isEqualTo(boardId);
    assertThat(selection.getBoardVenueId()).isEqualTo(boardVenueId);
    assertThat(selection.getParticipantId()).isEqualTo(participantId);
    assertThat(selection.getState()).isEqualTo("CHOSEN");
  }
}
