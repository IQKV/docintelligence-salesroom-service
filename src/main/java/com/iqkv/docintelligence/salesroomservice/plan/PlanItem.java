package com.iqkv.docintelligence.salesroomservice.plan;

import java.time.Instant;
import java.time.LocalDate;
import java.util.UUID;

/**
 * Row model for {@code salesroom_plan_items}.
 */
public class PlanItem {

  private UUID id;
  private UUID boardId;
  private String title;
  private String ownerSide;
  private LocalDate dueDate;
  private boolean done;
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

  public String getTitle() {
    return title;
  }

  public void setTitle(final String title) {
    this.title = title;
  }

  public String getOwnerSide() {
    return ownerSide;
  }

  public void setOwnerSide(final String ownerSide) {
    this.ownerSide = ownerSide;
  }

  public LocalDate getDueDate() {
    return dueDate;
  }

  public void setDueDate(final LocalDate dueDate) {
    this.dueDate = dueDate;
  }

  public boolean isDone() {
    return done;
  }

  public void setDone(final boolean done) {
    this.done = done;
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
