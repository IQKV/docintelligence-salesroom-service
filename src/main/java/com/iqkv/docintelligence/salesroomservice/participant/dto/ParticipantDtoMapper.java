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
