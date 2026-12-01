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

package com.iqkv.docintelligence.salesroomservice.plan.dto;

import static org.assertj.core.api.Assertions.assertThat;

import java.time.Instant;
import java.time.LocalDate;
import java.util.UUID;

import com.iqkv.docintelligence.salesroomservice.plan.PlanItem;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

/**
 * Happy-path tests for {@link PlanDtoMapper}.
 */
class PlanDtoMapperTest {

  @Test
  @DisplayName("toResponse copies every plan item field")
  void shouldMapPlanItemToResponse() {
    // Arrange
    final var item = new PlanItem();
    item.setId(UUID.randomUUID());
    item.setBoardId(UUID.randomUUID());
    item.setTitle("Send contract");
    item.setOwnerSide("SELLER");
    item.setDueDate(LocalDate.of(2026, 1, 15));
    item.setDone(true);
    item.setPosition(2);
    item.setCreatedAt(Instant.parse("2026-01-01T00:00:00Z"));
    item.setUpdatedAt(Instant.parse("2026-01-02T00:00:00Z"));

    // Act
    final var response = PlanDtoMapper.toResponse(item);

    // Assert
    assertThat(response.id()).isEqualTo(item.getId());
    assertThat(response.boardId()).isEqualTo(item.getBoardId());
    assertThat(response.title()).isEqualTo("Send contract");
    assertThat(response.ownerSide()).isEqualTo("SELLER");
    assertThat(response.dueDate()).isEqualTo(LocalDate.of(2026, 1, 15));
    assertThat(response.done()).isTrue();
    assertThat(response.position()).isEqualTo(2);
    assertThat(response.createdAt()).isEqualTo(item.getCreatedAt());
    assertThat(response.updatedAt()).isEqualTo(item.getUpdatedAt());
  }

  @Test
  @DisplayName("toEntity assigns an id and defaults position to zero")
  void shouldMapCreateRequestToEntityWithDefaultPosition() {
    // Arrange
    final var boardId = UUID.randomUUID();
    final var request = new PlanDtos.PlanItemCreateRequest(
        boardId, "Send contract", "SELLER", LocalDate.of(2026, 1, 15), null);

    // Act
    final var item = PlanDtoMapper.toEntity(request);

    // Assert
    assertThat(item.getId()).isNotNull();
    assertThat(item.getBoardId()).isEqualTo(boardId);
    assertThat(item.getTitle()).isEqualTo("Send contract");
    assertThat(item.getOwnerSide()).isEqualTo("SELLER");
    assertThat(item.getDueDate()).isEqualTo(LocalDate.of(2026, 1, 15));
    assertThat(item.getPosition()).isZero();
  }

  @Test
  @DisplayName("toEntity keeps a provided position")
  void shouldMapCreateRequestToEntityWithPosition() {
    // Arrange
    final var request = new PlanDtos.PlanItemCreateRequest(
        UUID.randomUUID(), "Send contract", "SELLER", null, 4);

    // Act
    final var item = PlanDtoMapper.toEntity(request);

    // Assert
    assertThat(item.getPosition()).isEqualTo(4);
  }
}
