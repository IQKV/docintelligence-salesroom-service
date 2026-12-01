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

package com.iqkv.docintelligence.salesroomservice.approval.dto;

import static org.assertj.core.api.Assertions.assertThat;

import java.time.Instant;
import java.util.UUID;

import com.iqkv.docintelligence.salesroomservice.approval.Approval;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

/**
 * Happy-path tests for {@link ApprovalDtoMapper}.
 */
class ApprovalDtoMapperTest {

  @Test
  @DisplayName("toResponse copies every approval field")
  void shouldMapApprovalToResponse() {
    // Arrange
    final var approval = new Approval();
    approval.setId(UUID.randomUUID());
    approval.setBoardId(UUID.randomUUID());
    approval.setParticipantId(UUID.randomUUID());
    approval.setApprovedVenueId(UUID.randomUUID());
    approval.setContentHash("hash");
    approval.setSnapshot("{\"venue\":\"Grand Hall\"}");
    approval.setApproverName("Jane Doe");
    approval.setCreatedAt(Instant.parse("2026-01-01T00:00:00Z"));

    // Act
    final var response = ApprovalDtoMapper.toResponse(approval);

    // Assert
    assertThat(response.id()).isEqualTo(approval.getId());
    assertThat(response.boardId()).isEqualTo(approval.getBoardId());
    assertThat(response.participantId()).isEqualTo(approval.getParticipantId());
    assertThat(response.approvedVenueId()).isEqualTo(approval.getApprovedVenueId());
    assertThat(response.contentHash()).isEqualTo("hash");
    assertThat(response.snapshot()).isEqualTo("{\"venue\":\"Grand Hall\"}");
    assertThat(response.approverName()).isEqualTo("Jane Doe");
    assertThat(response.createdAt()).isEqualTo(approval.getCreatedAt());
  }

  @Test
  @DisplayName("toEntity assigns an id and hashes the snapshot")
  void shouldMapCreateRequestToEntity() {
    // Arrange
    final var boardId = UUID.randomUUID();
    final var participantId = UUID.randomUUID();
    final var approvedVenueId = UUID.randomUUID();
    final var request = new ApprovalDtos.ApprovalCreateRequest(
        participantId, approvedVenueId, "Jane Doe", "abc");

    // Act
    final var approval = ApprovalDtoMapper.toEntity(boardId, request);

    // Assert
    assertThat(approval.getId()).isNotNull();
    assertThat(approval.getBoardId()).isEqualTo(boardId);
    assertThat(approval.getParticipantId()).isEqualTo(participantId);
    assertThat(approval.getApprovedVenueId()).isEqualTo(approvedVenueId);
    assertThat(approval.getApproverName()).isEqualTo("Jane Doe");
    assertThat(approval.getSnapshot()).isEqualTo("abc");
    assertThat(approval.getContentHash())
        .isEqualTo("ba7816bf8f01cfea414140de5dae2223b00361a396177a9cb410ff61f20015ad");
  }
}
