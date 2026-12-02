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
