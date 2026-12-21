package com.iqkv.docintelligence.salesroomservice.participant.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import java.time.Instant;
import java.util.List;
import java.util.UUID;

/**
 * Request and response records for the participant surface.
 */
public final class ParticipantDtos {

  private ParticipantDtos() {
  }

  public record ParticipantResponse(
      UUID id,
      UUID boardId,
      String name,
      String email,
      String role,
      boolean emailGate,
      Instant openedAt,
      Instant createdAt,
      Instant updatedAt) {
  }

  public record ParticipantListResponse(List<ParticipantResponse> items) {
  }

  public record ParticipantCountResponse(UUID boardId, long total) {
  }

  public record ParticipantCreateRequest(
      @NotBlank String name,
      @NotBlank @Email String email,
      String role,
      Boolean emailGate) {
  }

  public record ParticipantPatchRequest(
      String name,
      String role,
      Boolean emailGate) {
  }
}
