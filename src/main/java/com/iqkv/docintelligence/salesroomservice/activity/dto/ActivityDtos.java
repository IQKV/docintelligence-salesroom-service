package com.iqkv.docintelligence.salesroomservice.activity.dto;

import jakarta.validation.constraints.NotNull;
import java.time.Instant;
import java.util.List;
import java.util.UUID;

/**
 * Request and response records for the activity feed surface.
 */
public final class ActivityDtos {

  private ActivityDtos() {
  }

  public record ActivityEntryResponse(
      UUID id,
      UUID boardId,
      UUID participantId,
      String actorSide,
      String eventType,
      String payload,
      Instant createdAt) {
  }

  public record ActivityFeedResponse(List<ActivityEntryResponse> items, long totalElements) {
  }

  public record ActivityCountResponse(UUID boardId, String eventType, long total) {
  }

  /**
   * Payload for recording an activity event. Used internally by other slices
   * and optionally exposed for direct recording.
   */
  public record ActivityRecordRequest(
      @NotNull UUID boardId,
      UUID participantId,
      @NotNull String actorSide,
      @NotNull String eventType,
      String payload) {
  }
}
