package com.iqkv.docintelligence.salesroomservice.participant;

import java.time.Instant;
import java.util.UUID;

/**
 * Row model for {@code salesroom_participants}.
 */
public class Participant {

  private UUID id;
  private UUID boardId;
  private String name;
  private String email;
  private String role;
  private boolean emailGate;
  private Instant openedAt;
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

  public String getName() {
    return name;
  }

  public void setName(final String name) {
    this.name = name;
  }

  public String getEmail() {
    return email;
  }

  public void setEmail(final String email) {
    this.email = email;
  }

  public String getRole() {
    return role;
  }

  public void setRole(final String role) {
    this.role = role;
  }

  public boolean isEmailGate() {
    return emailGate;
  }

  public void setEmailGate(final boolean emailGate) {
    this.emailGate = emailGate;
  }

  public Instant getOpenedAt() {
    return openedAt;
  }

  public void setOpenedAt(final Instant openedAt) {
    this.openedAt = openedAt;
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
