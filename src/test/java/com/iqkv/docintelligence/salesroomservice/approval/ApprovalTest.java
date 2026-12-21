package com.iqkv.docintelligence.salesroomservice.approval;

import static org.assertj.core.api.Assertions.assertThat;

import java.time.Instant;
import java.util.UUID;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

/**
 * Happy-path tests for the {@link Approval} row model.
 */
class ApprovalTest {

  @Test
  @DisplayName("getters return the values written through setters")
  void shouldGetAndSetAllFields() {
    // Arrange
    final var approval = new Approval();
    final var id = UUID.randomUUID();
    final var boardId = UUID.randomUUID();
    final var participantId = UUID.randomUUID();
    final var approvedVenueId = UUID.randomUUID();
    final var createdAt = Instant.parse("2026-01-01T00:00:00Z");

    // Act
    approval.setId(id);
    approval.setBoardId(boardId);
    approval.setParticipantId(participantId);
    approval.setApprovedVenueId(approvedVenueId);
    approval.setContentHash("abc123");
    approval.setSnapshot("{\"venue\":\"Grand Hall\"}");
    approval.setApproverName("Jane Doe");
    approval.setCreatedAt(createdAt);

    // Assert
    assertThat(approval.getId()).isEqualTo(id);
    assertThat(approval.getBoardId()).isEqualTo(boardId);
    assertThat(approval.getParticipantId()).isEqualTo(participantId);
    assertThat(approval.getApprovedVenueId()).isEqualTo(approvedVenueId);
    assertThat(approval.getContentHash()).isEqualTo("abc123");
    assertThat(approval.getSnapshot()).isEqualTo("{\"venue\":\"Grand Hall\"}");
    assertThat(approval.getApproverName()).isEqualTo("Jane Doe");
    assertThat(approval.getCreatedAt()).isEqualTo(createdAt);
  }
}
