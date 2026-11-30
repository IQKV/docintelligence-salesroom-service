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
import jakarta.validation.constraints.NotNull;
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

  /**
   * Payload for submitting or replacing a form answer.
   * Upserting on {@code (board_id, field_key)} so only one answer per field is kept.
   */
  public record FormAnswerSubmitRequest(
      @NotNull UUID boardId,
      UUID participantId,
      @NotBlank String fieldKey,
      @NotBlank String value,
      @NotNull String answeredBy) {
  }
}
