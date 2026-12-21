package com.iqkv.docintelligence.salesroomservice.approval;

import java.time.Instant;
import java.util.UUID;

/**
 * Row model for {@code salesroom_approvals}. Immutable after insert — no {@code updatedAt}.
 */
public class Approval {

  private UUID id;
  private UUID boardId;
  private UUID participantId;
  private UUID approvedVenueId;
  private String contentHash;
  private String snapshot;
  private String approverName;
  private Instant createdAt;

  public UUID getId() {
    return id;
  }

  public void setId(final UUID id) {
    this.id = id;
  }

  public UUID getBoardId() {
    return boardId;
  }

  public void setBoardId(final UUID boardId) {
    this.boardId = boardId;
  }

  public UUID getParticipantId() {
    return participantId;
  }

  public void setParticipantId(final UUID participantId) {
    this.participantId = participantId;
  }

  public UUID getApprovedVenueId() {
    return approvedVenueId;
  }

  public void setApprovedVenueId(final UUID approvedVenueId) {
    this.approvedVenueId = approvedVenueId;
  }

  public String getContentHash() {
    return contentHash;
  }

  public void setContentHash(final String contentHash) {
    this.contentHash = contentHash;
  }

  public String getSnapshot() {
    return snapshot;
  }

  public void setSnapshot(final String snapshot) {
    this.snapshot = snapshot;
  }

  public String getApproverName() {
    return approverName;
  }

  public void setApproverName(final String approverName) {
    this.approverName = approverName;
  }

  public Instant getCreatedAt() {
    return createdAt;
  }

  public void setCreatedAt(final Instant createdAt) {
    this.createdAt = createdAt;
  }
}
