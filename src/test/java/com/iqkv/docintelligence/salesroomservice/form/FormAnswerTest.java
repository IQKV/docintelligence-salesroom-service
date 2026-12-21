package com.iqkv.docintelligence.salesroomservice.form;

import static org.assertj.core.api.Assertions.assertThat;

import java.time.Instant;
import java.util.UUID;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

/**
 * Happy-path tests for the {@link FormAnswer} row model.
 */
class FormAnswerTest {

  @Test
  @DisplayName("getters return the values written through setters")
  void shouldGetAndSetAllFields() {
    // Arrange
    final var answer = new FormAnswer();
    final var id = UUID.randomUUID();
    final var boardId = UUID.randomUUID();
    final var participantId = UUID.randomUUID();
    final var createdAt = Instant.parse("2026-01-01T00:00:00Z");
    final var updatedAt = Instant.parse("2026-01-02T00:00:00Z");

    // Act
    answer.setId(id);
    answer.setBoardId(boardId);
    answer.setParticipantId(participantId);
    answer.setFieldKey("budget");
    answer.setValue("10000");
    answer.setAnsweredBy("Jane Doe");
    answer.setCreatedAt(createdAt);
    answer.setUpdatedAt(updatedAt);

    // Assert
    assertThat(answer.getId()).isEqualTo(id);
    assertThat(answer.getBoardId()).isEqualTo(boardId);
    assertThat(answer.getParticipantId()).isEqualTo(participantId);
    assertThat(answer.getFieldKey()).isEqualTo("budget");
    assertThat(answer.getValue()).isEqualTo("10000");
    assertThat(answer.getAnsweredBy()).isEqualTo("Jane Doe");
    assertThat(answer.getCreatedAt()).isEqualTo(createdAt);
    assertThat(answer.getUpdatedAt()).isEqualTo(updatedAt);
  }
}
