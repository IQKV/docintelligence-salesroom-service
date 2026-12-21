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
