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
