package com.iqkv.docintelligence.salesroomservice.activity;

import java.time.Instant;
import java.util.UUID;

/**
 * Row model for {@code salesroom_activity}. Append-only — no {@code updatedAt}.
 */
public class ActivityEntry {

  private UUID id;
  private UUID boardId;
  private UUID participantId;
  private String actorSide;
  private String eventType;
  private String payload;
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

  public String getActorSide() {
    return actorSide;
  }

  public void setActorSide(final String actorSide) {
    this.actorSide = actorSide;
  }

  public String getEventType() {
    return eventType;
  }

  public void setEventType(final String eventType) {
    this.eventType = eventType;
  }

  public String getPayload() {
    return payload;
  }

  public void setPayload(final String payload) {
    this.payload = payload;
  }

  public Instant getCreatedAt() {
    return createdAt;
  }

  public void setCreatedAt(final Instant createdAt) {
    this.createdAt = createdAt;
  }
}
