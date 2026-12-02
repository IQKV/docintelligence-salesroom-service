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
