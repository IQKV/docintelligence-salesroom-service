package com.iqkv.docintelligence.salesroomservice.plan;

import static org.assertj.core.api.Assertions.assertThat;

import java.time.Instant;
import java.time.LocalDate;
import java.util.UUID;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

/**
 * Happy-path tests for the {@link PlanItem} row model.
 */
class PlanItemTest {

  @Test
  @DisplayName("getters return the values written through setters")
  void shouldGetAndSetAllFields() {
    // Arrange
    final var item = new PlanItem();
    final var id = UUID.randomUUID();
    final var boardId = UUID.randomUUID();
    final var dueDate = LocalDate.of(2026, 1, 15);
    final var createdAt = Instant.parse("2026-01-01T00:00:00Z");
    final var updatedAt = Instant.parse("2026-01-02T00:00:00Z");

    // Act
    item.setId(id);
    item.setBoardId(boardId);
    item.setTitle("Send contract");
    item.setOwnerSide("SELLER");
    item.setDueDate(dueDate);
    item.setDone(true);
    item.setPosition(2);
    item.setCreatedAt(createdAt);
    item.setUpdatedAt(updatedAt);

    // Assert
    assertThat(item.getId()).isEqualTo(id);
    assertThat(item.getBoardId()).isEqualTo(boardId);
    assertThat(item.getTitle()).isEqualTo("Send contract");
    assertThat(item.getOwnerSide()).isEqualTo("SELLER");
    assertThat(item.getDueDate()).isEqualTo(dueDate);
    assertThat(item.isDone()).isTrue();
    assertThat(item.getPosition()).isEqualTo(2);
    assertThat(item.getCreatedAt()).isEqualTo(createdAt);
    assertThat(item.getUpdatedAt()).isEqualTo(updatedAt);
  }
}
