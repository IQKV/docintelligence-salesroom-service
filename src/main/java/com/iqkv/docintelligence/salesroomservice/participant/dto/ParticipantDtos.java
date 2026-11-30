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

package com.iqkv.docintelligence.salesroomservice.participant.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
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

  public record ParticipantCreateRequest(
      @NotNull UUID boardId,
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
