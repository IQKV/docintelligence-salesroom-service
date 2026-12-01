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

package com.iqkv.docintelligence.salesroomservice.comment;

import java.time.Instant;
import java.util.UUID;

/**
 * Row model for {@code salesroom_comments}.
 */
public class Comment {

  private UUID id;
  private UUID boardId;
  private UUID boardVenueId;
  private UUID participantId;
  /** JWT user_id of the planner who posted; null on client-side comments. */
  private UUID authorUserId;
  private String authorSide;
  private boolean internal;
  private String body;
  private Instant createdAt;
  private Instant updatedAt;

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

  public UUID getBoardVenueId() {
    return boardVenueId;
  }

  public void setBoardVenueId(final UUID boardVenueId) {
    this.boardVenueId = boardVenueId;
  }

  public UUID getParticipantId() {
    return participantId;
  }

  public void setParticipantId(final UUID participantId) {
    this.participantId = participantId;
  }

  public UUID getAuthorUserId() {
    return authorUserId;
  }

  public void setAuthorUserId(final UUID authorUserId) {
    this.authorUserId = authorUserId;
  }

  public String getAuthorSide() {
    return authorSide;
  }

  public void setAuthorSide(final String authorSide) {
    this.authorSide = authorSide;
  }

  public boolean isInternal() {
    return internal;
  }

  public void setInternal(final boolean internal) {
    this.internal = internal;
  }

  public String getBody() {
    return body;
  }

  public void setBody(final String body) {
    this.body = body;
  }

  public Instant getCreatedAt() {
    return createdAt;
  }

  public void setCreatedAt(final Instant createdAt) {
    this.createdAt = createdAt;
  }

  public Instant getUpdatedAt() {
    return updatedAt;
  }

  public void setUpdatedAt(final Instant updatedAt) {
    this.updatedAt = updatedAt;
  }
}
