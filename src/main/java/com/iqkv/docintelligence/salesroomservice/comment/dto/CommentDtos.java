package com.iqkv.docintelligence.salesroomservice.comment.dto;

import jakarta.validation.constraints.NotBlank;
import java.time.Instant;
import java.util.List;
import java.util.UUID;

/**
 * Request and response records for the comment surface.
 */
public final class CommentDtos {

  private CommentDtos() {
  }

  public record CommentResponse(
      UUID id,
      UUID boardId,
      UUID boardVenueId,
      UUID participantId,
      UUID authorUserId,
      String authorSide,
      boolean internal,
      String body,
      Instant createdAt,
      Instant updatedAt) {
  }

  public record CommentListResponse(List<CommentResponse> items) {
  }

  public record CommentCountResponse(UUID boardId, UUID boardVenueId, long total) {
  }

  /**
   * Payload for posting a comment. The board comes from the path. {@code boardVenueId}
   * optionally scopes the comment to one venue of that board. {@code internal} marks the
   * note planner-only. The author identity is derived from the JWT — never the body.
   */
  public record CommentCreateRequest(
      UUID boardVenueId,
      Boolean internal,
      @NotBlank String body) {
  }

  public record CommentUpdateBodyRequest(@NotBlank String body) {
  }
}
