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

import java.time.Instant;
import java.util.UUID;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

/**
 * Happy-path tests for the {@link Board} row model.
 */
class BoardTest {

  @Test
  @DisplayName("getters return the values written through setters")
  void shouldGetAndSetAllFields() {
    // Arrange
    final var board = new Board();
    final var id = UUID.randomUUID();
    final var selectedVenueId = UUID.randomUUID();
    final var createdBy = UUID.randomUUID();
    final var sharedAt = Instant.parse("2026-01-02T00:00:00Z");
    final var approvedAt = Instant.parse("2026-01-03T00:00:00Z");
    final var createdAt = Instant.parse("2026-01-01T00:00:00Z");
    final var updatedAt = Instant.parse("2026-01-04T00:00:00Z");

    // Act
    board.setId(id);
    board.setSlug("abcdef123456");
    board.setShareToken("share-token");
    board.setTitle("Annual kickoff");
    board.setStatus("DRAFT");
    board.setEventContext("{\"city\":\"Sofia\"}");
    board.setBranding("{\"logo\":\"x\"}");
    board.setFormFields("[{\"key\":\"budget\"}]");
    board.setSelectedVenueId(selectedVenueId);
    board.setCreatedBy(createdBy);
    board.setSharedAt(sharedAt);
    board.setApprovedAt(approvedAt);
    board.setCreatedAt(createdAt);
    board.setUpdatedAt(updatedAt);

    // Assert
    assertThat(board.getId()).isEqualTo(id);
    assertThat(board.getSlug()).isEqualTo("abcdef123456");
    assertThat(board.getShareToken()).isEqualTo("share-token");
    assertThat(board.getTitle()).isEqualTo("Annual kickoff");
    assertThat(board.getStatus()).isEqualTo("DRAFT");
    assertThat(board.getEventContext()).isEqualTo("{\"city\":\"Sofia\"}");
    assertThat(board.getBranding()).isEqualTo("{\"logo\":\"x\"}");
    assertThat(board.getFormFields()).isEqualTo("[{\"key\":\"budget\"}]");
    assertThat(board.getSelectedVenueId()).isEqualTo(selectedVenueId);
    assertThat(board.getCreatedBy()).isEqualTo(createdBy);
    assertThat(board.getSharedAt()).isEqualTo(sharedAt);
    assertThat(board.getApprovedAt()).isEqualTo(approvedAt);
    assertThat(board.getCreatedAt()).isEqualTo(createdAt);
    assertThat(board.getUpdatedAt()).isEqualTo(updatedAt);
  }
}
