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

package com.iqkv.docintelligence.salesroomservice.selection;

import static org.assertj.core.api.Assertions.assertThat;

import java.time.Instant;
import java.util.UUID;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

/**
 * Happy-path tests for the {@link Selection} row model.
 */
class SelectionTest {

  @Test
  @DisplayName("getters return the values written through setters")
  void shouldGetAndSetAllFields() {
    // Arrange
    final var selection = new Selection();
    final var id = UUID.randomUUID();
    final var boardId = UUID.randomUUID();
    final var boardVenueId = UUID.randomUUID();
    final var participantId = UUID.randomUUID();
    final var createdAt = Instant.parse("2026-01-01T00:00:00Z");
    final var updatedAt = Instant.parse("2026-01-02T00:00:00Z");

    // Act
    selection.setId(id);
    selection.setBoardId(boardId);
    selection.setBoardVenueId(boardVenueId);
    selection.setParticipantId(participantId);
    selection.setState("FAVOURITE");
    selection.setCreatedAt(createdAt);
    selection.setUpdatedAt(updatedAt);

    // Assert
    assertThat(selection.getId()).isEqualTo(id);
    assertThat(selection.getBoardId()).isEqualTo(boardId);
    assertThat(selection.getBoardVenueId()).isEqualTo(boardVenueId);
    assertThat(selection.getParticipantId()).isEqualTo(participantId);
    assertThat(selection.getState()).isEqualTo("FAVOURITE");
    assertThat(selection.getCreatedAt()).isEqualTo(createdAt);
    assertThat(selection.getUpdatedAt()).isEqualTo(updatedAt);
  }
}
