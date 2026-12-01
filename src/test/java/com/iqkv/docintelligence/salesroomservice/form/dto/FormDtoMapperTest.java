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

package com.iqkv.docintelligence.salesroomservice.form.dto;

import static org.assertj.core.api.Assertions.assertThat;

import java.time.Instant;
import java.util.UUID;

import com.iqkv.docintelligence.salesroomservice.form.FormAnswer;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

/**
 * Happy-path tests for {@link FormDtoMapper}.
 */
class FormDtoMapperTest {

  @Test
  @DisplayName("toResponse copies every form answer field")
  void shouldMapAnswerToResponse() {
    // Arrange
    final var answer = new FormAnswer();
    answer.setId(UUID.randomUUID());
    answer.setBoardId(UUID.randomUUID());
    answer.setParticipantId(UUID.randomUUID());
    answer.setFieldKey("budget");
    answer.setValue("10000");
    answer.setAnsweredBy("Jane Doe");
    answer.setCreatedAt(Instant.parse("2026-01-01T00:00:00Z"));
    answer.setUpdatedAt(Instant.parse("2026-01-02T00:00:00Z"));

    // Act
    final var response = FormDtoMapper.toResponse(answer);

    // Assert
    assertThat(response.id()).isEqualTo(answer.getId());
    assertThat(response.boardId()).isEqualTo(answer.getBoardId());
    assertThat(response.participantId()).isEqualTo(answer.getParticipantId());
    assertThat(response.fieldKey()).isEqualTo("budget");
    assertThat(response.value()).isEqualTo("10000");
    assertThat(response.answeredBy()).isEqualTo("Jane Doe");
    assertThat(response.createdAt()).isEqualTo(answer.getCreatedAt());
    assertThat(response.updatedAt()).isEqualTo(answer.getUpdatedAt());
  }

  @Test
  @DisplayName("toEntity assigns an id and copies the submitted values")
  void shouldMapSubmitRequestToEntity() {
    // Arrange
    final var boardId = UUID.randomUUID();
    final var participantId = UUID.randomUUID();
    final var request = new FormDtos.FormAnswerSubmitRequest(
        boardId, participantId, "budget", "10000", "Jane Doe");

    // Act
    final var answer = FormDtoMapper.toEntity(request);

    // Assert
    assertThat(answer.getId()).isNotNull();
    assertThat(answer.getBoardId()).isEqualTo(boardId);
    assertThat(answer.getParticipantId()).isEqualTo(participantId);
    assertThat(answer.getFieldKey()).isEqualTo("budget");
    assertThat(answer.getValue()).isEqualTo("10000");
    assertThat(answer.getAnsweredBy()).isEqualTo("Jane Doe");
  }
}
