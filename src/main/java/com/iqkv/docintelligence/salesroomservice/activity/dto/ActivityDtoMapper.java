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

import java.util.UUID;

import com.iqkv.docintelligence.salesroomservice.activity.ActivityEntry;

/**
 * Static translation between {@link ActivityEntry} rows and {@link ActivityDtos} records.
 */
public final class ActivityDtoMapper {

  private ActivityDtoMapper() {
  }

  public static ActivityDtos.ActivityEntryResponse toResponse(final ActivityEntry e) {
    return new ActivityDtos.ActivityEntryResponse(
        e.getId(), e.getBoardId(), e.getParticipantId(),
        e.getActorSide(), e.getEventType(), e.getPayload(), e.getCreatedAt());
  }

  public static ActivityEntry toEntity(final ActivityDtos.ActivityRecordRequest request) {
    final ActivityEntry e = new ActivityEntry();
    e.setId(UUID.randomUUID());
    e.setBoardId(request.boardId());
    e.setParticipantId(request.participantId());
    e.setActorSide(request.actorSide());
    e.setEventType(request.eventType());
    e.setPayload(request.payload() != null ? request.payload() : "{}");
    return e;
  }
}
