package com.iqkv.docintelligence.salesroomservice.board;

import static org.assertj.core.api.Assertions.assertThat;

import java.time.Instant;
import java.util.UUID;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

/**
 * Happy-path tests for the {@link BoardVenue} row model.
 */
class BoardVenueTest {

  @Test
  @DisplayName("getters return the values written through setters")
  void shouldGetAndSetAllFields() {
    // Arrange
    final var bv = new BoardVenue();
    final var id = UUID.randomUUID();
    final var boardId = UUID.randomUUID();
    final var venueId = UUID.randomUUID();
    final var createdAt = Instant.parse("2026-01-01T00:00:00Z");
    final var updatedAt = Instant.parse("2026-01-02T00:00:00Z");

    // Act
    bv.setId(id);
    bv.setBoardId(boardId);
    bv.setVenueId(venueId);
    bv.setVenueSnapshot("{\"name\":\"Grand Hall\"}");
    bv.setOptions("[{\"label\":\"Buffet\"}]");
    bv.setMedia("[{\"key\":\"photo\"}]");
    bv.setAnnotation("Great acoustics");
    bv.setPosition(3);
    bv.setCreatedAt(createdAt);
    bv.setUpdatedAt(updatedAt);

    // Assert
    assertThat(bv.getId()).isEqualTo(id);
    assertThat(bv.getBoardId()).isEqualTo(boardId);
    assertThat(bv.getVenueId()).isEqualTo(venueId);
    assertThat(bv.getVenueSnapshot()).isEqualTo("{\"name\":\"Grand Hall\"}");
    assertThat(bv.getOptions()).isEqualTo("[{\"label\":\"Buffet\"}]");
    assertThat(bv.getMedia()).isEqualTo("[{\"key\":\"photo\"}]");
    assertThat(bv.getAnnotation()).isEqualTo("Great acoustics");
    assertThat(bv.getPosition()).isEqualTo(3);
    assertThat(bv.getCreatedAt()).isEqualTo(createdAt);
    assertThat(bv.getUpdatedAt()).isEqualTo(updatedAt);
  }
}
