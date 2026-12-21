package com.iqkv.docintelligence.salesroomservice.selection;

import java.time.Instant;
import java.util.UUID;

/**
 * Row model for {@code salesroom_selections}.
 */
public class Selection {

  private UUID id;
  private UUID boardId;
  private UUID boardVenueId;
  private UUID participantId;
  private String state;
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

  public String getState() {
    return state;
  }

  public void setState(final String state) {
    this.state = state;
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
