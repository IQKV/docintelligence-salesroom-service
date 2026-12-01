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

package com.iqkv.docintelligence.salesroomservice.form;

import java.time.Instant;
import java.util.UUID;

/**
 * Row model for {@code salesroom_form_answers}.
 */
public class FormAnswer {

  private UUID id;
  private UUID boardId;
  private UUID participantId;
  private String fieldKey;
  private String value;
  private String answeredBy;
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

  public UUID getParticipantId() {
    return participantId;
  }

  public void setParticipantId(final UUID participantId) {
    this.participantId = participantId;
  }

  public String getFieldKey() {
    return fieldKey;
  }

  public void setFieldKey(final String fieldKey) {
    this.fieldKey = fieldKey;
  }

  public String getValue() {
    return value;
  }

  public void setValue(final String value) {
    this.value = value;
  }

  public String getAnsweredBy() {
    return answeredBy;
  }

  public void setAnsweredBy(final String answeredBy) {
    this.answeredBy = answeredBy;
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
