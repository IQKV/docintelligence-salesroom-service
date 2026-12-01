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

import java.util.UUID;

import com.iqkv.docintelligence.salesroomservice.participant.Participant;

/**
 * Static translation between {@link Participant} rows and {@link ParticipantDtos} records.
 */
public final class ParticipantDtoMapper {

  private ParticipantDtoMapper() {
  }

  public static ParticipantDtos.ParticipantResponse toResponse(final Participant p) {
    return new ParticipantDtos.ParticipantResponse(
        p.getId(), p.getBoardId(), p.getName(), p.getEmail(),
        p.getRole(), p.isEmailGate(), p.getOpenedAt(), p.getCreatedAt(), p.getUpdatedAt());
  }

  public static Participant toEntity(final UUID boardId,
                                     final ParticipantDtos.ParticipantCreateRequest request) {
    final Participant p = new Participant();
    p.setId(UUID.randomUUID());
    p.setBoardId(boardId);
    p.setName(request.name());
    p.setEmail(request.email());
    p.setRole(request.role() != null ? request.role() : "CLIENT_CONTACT");
    p.setEmailGate(request.emailGate() != null && request.emailGate());
    return p;
  }
}
