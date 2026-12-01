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

package com.iqkv.docintelligence.salesroomservice.activity.dto;

import static org.assertj.core.api.Assertions.assertThat;

import java.time.Instant;
import java.util.UUID;

import com.iqkv.docintelligence.salesroomservice.activity.ActivityEntry;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

/**
 * Happy-path tests for {@link ActivityDtoMapper}.
 */
class ActivityDtoMapperTest {

  @Test
  @DisplayName("toResponse copies every activity entry field")
  void shouldMapEntryToResponse() {
    // Arrange
    final var entry = new ActivityEntry();
    entry.setId(UUID.randomUUID());
    entry.setBoardId(UUID.randomUUID());
    entry.setParticipantId(UUID.randomUUID());
    entry.setActorSide("CLIENT");
    entry.setEventType("PAGE_VIEW");
    entry.setPayload("{\"page\":\"overview\"}");
    entry.setCreatedAt(Instant.parse("2026-01-01T00:00:00Z"));

    // Act
    final var response = ActivityDtoMapper.toResponse(entry);

    // Assert
    assertThat(response.id()).isEqualTo(entry.getId());
    assertThat(response.boardId()).isEqualTo(entry.getBoardId());
    assertThat(response.participantId()).isEqualTo(entry.getParticipantId());
    assertThat(response.actorSide()).isEqualTo("CLIENT");
    assertThat(response.eventType()).isEqualTo("PAGE_VIEW");
    assertThat(response.payload()).isEqualTo("{\"page\":\"overview\"}");
    assertThat(response.createdAt()).isEqualTo(entry.getCreatedAt());
  }

  @Test
  @DisplayName("toEntity assigns an id and defaults the payload to an empty object")
  void shouldMapRecordRequestToEntityWithDefaultPayload() {
    // Arrange
    final var boardId = UUID.randomUUID();
    final var request = new ActivityDtos.ActivityRecordRequest(boardId, null, "CLIENT", "PAGE_VIEW", null);

    // Act
    final var entry = ActivityDtoMapper.toEntity(request);

    // Assert
    assertThat(entry.getId()).isNotNull();
    assertThat(entry.getBoardId()).isEqualTo(boardId);
    assertThat(entry.getParticipantId()).isNull();
    assertThat(entry.getActorSide()).isEqualTo("CLIENT");
    assertThat(entry.getEventType()).isEqualTo("PAGE_VIEW");
    assertThat(entry.getPayload()).isEqualTo("{}");
  }

  @Test
  @DisplayName("toEntity keeps a provided payload")
  void shouldMapRecordRequestToEntityWithPayload() {
    // Arrange
    final var request = new ActivityDtos.ActivityRecordRequest(
        UUID.randomUUID(), UUID.randomUUID(), "SELLER", "COMMENT", "{\"page\":\"overview\"}");

    // Act
    final var entry = ActivityDtoMapper.toEntity(request);

    // Assert
    assertThat(entry.getPayload()).isEqualTo("{\"page\":\"overview\"}");
  }
}
