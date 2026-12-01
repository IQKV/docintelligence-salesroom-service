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

package com.iqkv.docintelligence.salesroomservice.board;

import java.time.Instant;
import java.util.UUID;

/**
 * Row model for {@code salesroom_board_venues}.
 */
public class BoardVenue {

  private UUID id;
  private UUID boardId;
  private UUID venueId;
  private String venueSnapshot;
  private String options;
  private String media;
  private String annotation;
  private int position;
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

  public UUID getVenueId() {
    return venueId;
  }

  public void setVenueId(final UUID venueId) {
    this.venueId = venueId;
  }

  public String getVenueSnapshot() {
    return venueSnapshot;
  }

  public void setVenueSnapshot(final String venueSnapshot) {
    this.venueSnapshot = venueSnapshot;
  }

  public String getOptions() {
    return options;
  }

  public void setOptions(final String options) {
    this.options = options;
  }

  public String getMedia() {
    return media;
  }

  public void setMedia(final String media) {
    this.media = media;
  }

  public String getAnnotation() {
    return annotation;
  }

  public void setAnnotation(final String annotation) {
    this.annotation = annotation;
  }

  public int getPosition() {
    return position;
  }

  public void setPosition(final int position) {
    this.position = position;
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
