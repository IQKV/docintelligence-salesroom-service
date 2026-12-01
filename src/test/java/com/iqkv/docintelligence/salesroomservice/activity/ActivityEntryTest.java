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
