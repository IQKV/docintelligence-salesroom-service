package com.iqkv.docintelligence.salesroomservice.participant;

import static org.assertj.core.api.Assertions.assertThat;

import java.time.Instant;
import java.util.UUID;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

/**
 * Happy-path tests for the {@link Participant} row model.
 */
class ParticipantTest {

  @Test
  @DisplayName("getters return the values written through setters")
  void shouldGetAndSetAllFields() {
    // Arrange
    final var participant = new Participant();
    final var id = UUID.randomUUID();
    final var boardId = UUID.randomUUID();
    final var openedAt = Instant.parse("2026-01-02T00:00:00Z");
    final var createdAt = Instant.parse("2026-01-01T00:00:00Z");
    final var updatedAt = Instant.parse("2026-01-03T00:00:00Z");

    // Act
    participant.setId(id);
    participant.setBoardId(boardId);
    participant.setName("Jane Doe");
    participant.setEmail("jane@example.com");
    participant.setRole("CLIENT_CONTACT");
    participant.setEmailGate(true);
    participant.setOpenedAt(openedAt);
    participant.setCreatedAt(createdAt);
    participant.setUpdatedAt(updatedAt);

    // Assert
    assertThat(participant.getId()).isEqualTo(id);
    assertThat(participant.getBoardId()).isEqualTo(boardId);
    assertThat(participant.getName()).isEqualTo("Jane Doe");
    assertThat(participant.getEmail()).isEqualTo("jane@example.com");
    assertThat(participant.getRole()).isEqualTo("CLIENT_CONTACT");
    assertThat(participant.isEmailGate()).isTrue();
    assertThat(participant.getOpenedAt()).isEqualTo(openedAt);
    assertThat(participant.getCreatedAt()).isEqualTo(createdAt);
    assertThat(participant.getUpdatedAt()).isEqualTo(updatedAt);
  }
}
