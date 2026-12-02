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

package com.iqkv.docintelligence.salesroomservice.comment.dto;

import static org.assertj.core.api.Assertions.assertThat;

import java.time.Instant;
import java.util.UUID;

import com.iqkv.docintelligence.salesroomservice.comment.Comment;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

/**
 * Happy-path tests for {@link CommentDtoMapper}.
 */
class CommentDtoMapperTest {

  @Test
  @DisplayName("toResponse copies every comment field")
  void shouldMapCommentToResponse() {
    // Arrange
    final var comment = new Comment();
    comment.setId(UUID.randomUUID());
    comment.setBoardId(UUID.randomUUID());
    comment.setBoardVenueId(UUID.randomUUID());
    comment.setParticipantId(UUID.randomUUID());
    comment.setAuthorSide("SELLER");
    comment.setInternal(true);
    comment.setBody("Internal note");
    comment.setCreatedAt(Instant.parse("2026-01-01T00:00:00Z"));
    comment.setUpdatedAt(Instant.parse("2026-01-02T00:00:00Z"));

    // Act
    final var response = CommentDtoMapper.toResponse(comment);

    // Assert
    assertThat(response.id()).isEqualTo(comment.getId());
    assertThat(response.boardId()).isEqualTo(comment.getBoardId());
    assertThat(response.boardVenueId()).isEqualTo(comment.getBoardVenueId());
    assertThat(response.participantId()).isEqualTo(comment.getParticipantId());
    assertThat(response.authorSide()).isEqualTo("SELLER");
    assertThat(response.internal()).isTrue();
    assertThat(response.body()).isEqualTo("Internal note");
    assertThat(response.createdAt()).isEqualTo(comment.getCreatedAt());
    assertThat(response.updatedAt()).isEqualTo(comment.getUpdatedAt());
  }

  @Test
  @DisplayName("toEntity assigns an id and defaults internal to false")
  void shouldMapCreateRequestToEntityWithNullInternal() {
    // Arrange
    final var boardId = UUID.randomUUID();
    final var authorUserId = UUID.randomUUID();
    final var request = new CommentDtos.CommentCreateRequest(null, null, "Hello");

    // Act
    final var comment = CommentDtoMapper.toEntity(boardId, authorUserId, request);

    // Assert
    assertThat(comment.getId()).isNotNull();
    assertThat(comment.getBoardId()).isEqualTo(boardId);
    assertThat(comment.getAuthorUserId()).isEqualTo(authorUserId);
    assertThat(comment.getAuthorSide()).isEqualTo("PLANNER");
    assertThat(comment.isInternal()).isFalse();
    assertThat(comment.getBody()).isEqualTo("Hello");
  }

  @Test
  @DisplayName("toEntity keeps an explicit internal flag")
  void shouldMapCreateRequestToEntityWithInternal() {
    // Arrange
    final var request = new CommentDtos.CommentCreateRequest(null, true, "Note");

    // Act
    final var comment = CommentDtoMapper.toEntity(UUID.randomUUID(), UUID.randomUUID(), request);

    // Assert
    assertThat(comment.isInternal()).isTrue();
  }
}
