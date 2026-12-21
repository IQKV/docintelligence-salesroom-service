package com.iqkv.docintelligence.salesroomservice.participant;

import java.util.UUID;

import com.iqkv.docintelligence.salesroomservice.participant.dto.ParticipantDtos;

/**
 * Use cases over {@code salesroom_participants}.
 *
 * <p>Listing is open to any tenant member of the owning board. Mutations require the caller
 * to be the board's creator, unless {@code canEditAny} is set (TENANT_OWNER / ADMIN override).
 * Rows are always resolved within the given board — a participant id from another board
 * yields {@link ParticipantNotFoundException}.
 */
public interface ParticipantService {

  ParticipantDtos.ParticipantListResponse listByBoard(UUID boardId);

  ParticipantDtos.ParticipantCountResponse countByBoard(UUID boardId);

  ParticipantDtos.ParticipantResponse getById(UUID boardId, UUID id);

  ParticipantDtos.ParticipantResponse create(UUID boardId,
                                              ParticipantDtos.ParticipantCreateRequest request,
                                              UUID actorId, boolean canEditAny);

  ParticipantDtos.ParticipantResponse patch(UUID boardId, UUID id,
                                             ParticipantDtos.ParticipantPatchRequest request,
                                             UUID actorId, boolean canEditAny);

  void delete(UUID boardId, UUID id, UUID actorId, boolean canEditAny);
}
