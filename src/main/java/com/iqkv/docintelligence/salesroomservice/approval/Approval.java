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
