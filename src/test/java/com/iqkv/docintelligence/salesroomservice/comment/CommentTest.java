package com.iqkv.docintelligence.salesroomservice.comment;

import static org.assertj.core.api.Assertions.assertThat;

import java.time.Instant;
import java.util.UUID;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

/**
 * Happy-path tests for the {@link Comment} row model.
 */
class CommentTest {

  @Test
  @DisplayName("getters return the values written through setters")
  void shouldGetAndSetAllFields() {
    // Arrange
    final var comment = new Comment();
    final var id = UUID.randomUUID();
    final var boardId = UUID.randomUUID();
    final var boardVenueId = UUID.randomUUID();
    final var participantId = UUID.randomUUID();
    final var createdAt = Instant.parse("2026-01-01T00:00:00Z");
    final var updatedAt = Instant.parse("2026-01-02T00:00:00Z");

    // Act
    comment.setId(id);
    comment.setBoardId(boardId);
    comment.setBoardVenueId(boardVenueId);
    comment.setParticipantId(participantId);
    comment.setAuthorSide("SELLER");
    comment.setInternal(true);
    comment.setBody("Internal note");
    comment.setCreatedAt(createdAt);
    comment.setUpdatedAt(updatedAt);

    // Assert
    assertThat(comment.getId()).isEqualTo(id);
    assertThat(comment.getBoardId()).isEqualTo(boardId);
    assertThat(comment.getBoardVenueId()).isEqualTo(boardVenueId);
    assertThat(comment.getParticipantId()).isEqualTo(participantId);
    assertThat(comment.getAuthorSide()).isEqualTo("SELLER");
    assertThat(comment.isInternal()).isTrue();
    assertThat(comment.getBody()).isEqualTo("Internal note");
    assertThat(comment.getCreatedAt()).isEqualTo(createdAt);
    assertThat(comment.getUpdatedAt()).isEqualTo(updatedAt);
  }
}
