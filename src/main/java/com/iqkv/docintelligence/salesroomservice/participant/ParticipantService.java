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
