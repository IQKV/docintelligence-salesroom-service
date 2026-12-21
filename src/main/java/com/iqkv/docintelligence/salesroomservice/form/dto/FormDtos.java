package com.iqkv.docintelligence.salesroomservice.form.dto;

import jakarta.validation.constraints.NotBlank;
import java.time.Instant;
import java.util.List;
import java.util.UUID;

/**
 * Request and response records for the form-answer surface.
 */
public final class FormDtos {

  private FormDtos() {
  }

  public record FormAnswerResponse(
      UUID id,
      UUID boardId,
      UUID participantId,
      String fieldKey,
      String value,
      String answeredBy,
      Instant createdAt,
      Instant updatedAt) {
  }

  public record FormAnswerListResponse(List<FormAnswerResponse> items) {
  }

  public record FormAnswerCountResponse(UUID boardId, long total) {
  }

  /**
   * Payload for submitting or replacing a form answer. The board comes from the path;
   * {@code participantId} optionally links the answer to a board participant.
   * {@code answeredBy} is derived from the caller — always PLANNER on this surface.
   */
  public record FormAnswerSubmitRequest(
      UUID participantId,
      @NotBlank String fieldKey,
      @NotBlank String value) {
  }
}
