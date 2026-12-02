/*
 * Copyright 2026 iQKV Foundation Team.
 *
 * Licensed under the Apache License, Version 2.0 (the "License");
 * you may not use this file except in compliance with the License.
 * You may obtain a copy of the License at
 *
 *     http://www.apache.org/licenses/LICENSE-2.0
 *
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS,
 * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 * See the License for the specific language governing permissions and
 * limitations under the License.
 */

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
