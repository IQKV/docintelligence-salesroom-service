package com.iqkv.docintelligence.salesroomservice.selection.dto;

import jakarta.validation.constraints.NotNull;
import java.time.Instant;
import java.util.List;
import java.util.UUID;

/**
 * Request and response records for the selection surface.
 */
public final class SelectionDtos {

  private SelectionDtos() {
  }

  public record SelectionResponse(
      UUID id,
      UUID boardId,
      UUID boardVenueId,
      UUID participantId,
      String state,
      Instant createdAt,
      Instant updatedAt) {
  }

  public record SelectionListResponse(List<SelectionResponse> items) {
  }

  public record SelectionCountResponse(UUID boardId, long total) {
  }

  /**
   * Payload for {@code POST /selections} — upserts state on {@code (participant_id, board_venue_id)}.
   * The board comes from the path; both the venue and the participant must belong to it.
   * State must be one of: FAVOURITE, MAYBE, REJECTED, CHOSEN.
   */
  public record SelectionUpsertRequest(
      @NotNull UUID boardVenueId,
      @NotNull UUID participantId,
      @NotNull String state) {
  }
}
