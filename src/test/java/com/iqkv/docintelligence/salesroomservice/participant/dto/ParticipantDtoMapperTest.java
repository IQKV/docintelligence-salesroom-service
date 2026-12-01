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

package com.iqkv.docintelligence.salesroomservice.participant.dto;

import static org.assertj.core.api.Assertions.assertThat;

import java.time.Instant;
import java.util.UUID;

import com.iqkv.docintelligence.salesroomservice.participant.Participant;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

/**
 * Happy-path tests for {@link ParticipantDtoMapper}.
 */
class ParticipantDtoMapperTest {

  @Test
  @DisplayName("toResponse copies every participant field")
  void shouldMapParticipantToResponse() {
    // Arrange
    final var participant = new Participant();
    participant.setId(UUID.randomUUID());
    participant.setBoardId(UUID.randomUUID());
    participant.setName("Jane Doe");
    participant.setEmail("jane@example.com");
    participant.setRole("CLIENT_CONTACT");
    participant.setEmailGate(true);
    participant.setOpenedAt(Instant.parse("2026-01-02T00:00:00Z"));
    participant.setCreatedAt(Instant.parse("2026-01-01T00:00:00Z"));
    participant.setUpdatedAt(Instant.parse("2026-01-03T00:00:00Z"));

    // Act
    final var response = ParticipantDtoMapper.toResponse(participant);

    // Assert
    assertThat(response.id()).isEqualTo(participant.getId());
    assertThat(response.boardId()).isEqualTo(participant.getBoardId());
    assertThat(response.name()).isEqualTo("Jane Doe");
    assertThat(response.email()).isEqualTo("jane@example.com");
    assertThat(response.role()).isEqualTo("CLIENT_CONTACT");
    assertThat(response.emailGate()).isTrue();
    assertThat(response.openedAt()).isEqualTo(participant.getOpenedAt());
    assertThat(response.createdAt()).isEqualTo(participant.getCreatedAt());
    assertThat(response.updatedAt()).isEqualTo(participant.getUpdatedAt());
  }

  @Test
  @DisplayName("toEntity assigns an id and defaults role and email gate")
  void shouldMapCreateRequestToEntityWithDefaults() {
    // Arrange
    final var boardId = UUID.randomUUID();
    final var request = new ParticipantDtos.ParticipantCreateRequest(
        boardId, "Jane Doe", "jane@example.com", null, null);

    // Act
    final var participant = ParticipantDtoMapper.toEntity(request);

    // Assert
    assertThat(participant.getId()).isNotNull();
    assertThat(participant.getBoardId()).isEqualTo(boardId);
    assertThat(participant.getName()).isEqualTo("Jane Doe");
    assertThat(participant.getEmail()).isEqualTo("jane@example.com");
    assertThat(participant.getRole()).isEqualTo("CLIENT_CONTACT");
    assertThat(participant.isEmailGate()).isFalse();
  }

  @Test
  @DisplayName("toEntity keeps provided role and email gate")
  void shouldMapCreateRequestToEntityWithValues() {
    // Arrange
    final var request = new ParticipantDtos.ParticipantCreateRequest(
        UUID.randomUUID(), "Jane Doe", "jane@example.com", "SELLER", true);

    // Act
    final var participant = ParticipantDtoMapper.toEntity(request);

    // Assert
    assertThat(participant.getRole()).isEqualTo("SELLER");
    assertThat(participant.isEmailGate()).isTrue();
  }
}
