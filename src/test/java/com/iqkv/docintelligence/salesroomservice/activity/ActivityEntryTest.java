package com.iqkv.docintelligence.salesroomservice.activity;

import static org.assertj.core.api.Assertions.assertThat;

import java.time.Instant;
import java.util.UUID;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

/**
 * Happy-path tests for the {@link ActivityEntry} row model.
 */
class ActivityEntryTest {

  @Test
  @DisplayName("getters return the values written through setters")
  void shouldGetAndSetAllFields() {
    // Arrange
    final var entry = new ActivityEntry();
    final var id = UUID.randomUUID();
    final var boardId = UUID.randomUUID();
    final var participantId = UUID.randomUUID();
    final var createdAt = Instant.parse("2026-01-01T00:00:00Z");

    // Act
    entry.setId(id);
    entry.setBoardId(boardId);
    entry.setParticipantId(participantId);
    entry.setActorSide("CLIENT");
    entry.setEventType("PAGE_VIEW");
    entry.setPayload("{\"page\":\"overview\"}");
    entry.setCreatedAt(createdAt);

    // Assert
    assertThat(entry.getId()).isEqualTo(id);
    assertThat(entry.getBoardId()).isEqualTo(boardId);
    assertThat(entry.getParticipantId()).isEqualTo(participantId);
    assertThat(entry.getActorSide()).isEqualTo("CLIENT");
    assertThat(entry.getEventType()).isEqualTo("PAGE_VIEW");
    assertThat(entry.getPayload()).isEqualTo("{\"page\":\"overview\"}");
    assertThat(entry.getCreatedAt()).isEqualTo(createdAt);
  }
}
