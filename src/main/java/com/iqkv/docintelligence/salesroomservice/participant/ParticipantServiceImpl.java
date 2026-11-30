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

import com.iqkv.docintelligence.salesroomservice.participant.dto.ParticipantDtoMapper;
import com.iqkv.docintelligence.salesroomservice.participant.dto.ParticipantDtos;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * Use cases over {@code salesroom_participants}, backed by {@link ParticipantMapper}.
 */
@Service
@Transactional
public class ParticipantServiceImpl implements ParticipantService {

  private final ParticipantMapper mapper;

  public ParticipantServiceImpl(final ParticipantMapper mapper) {
    this.mapper = mapper;
  }

  @Override
  @Transactional(readOnly = true)
  public ParticipantDtos.ParticipantListResponse listByBoard(final UUID boardId) {
    return new ParticipantDtos.ParticipantListResponse(
        mapper.findByBoardId(boardId).stream().map(ParticipantDtoMapper::toResponse).toList());
  }

  @Override
  @Transactional(readOnly = true)
  public ParticipantDtos.ParticipantResponse getById(final UUID id) {
    return ParticipantDtoMapper.toResponse(require(id));
  }

  @Override
  public ParticipantDtos.ParticipantResponse create(final ParticipantDtos.ParticipantCreateRequest request) {
    final Participant p = ParticipantDtoMapper.toEntity(request);
    mapper.insert(p);
    return ParticipantDtoMapper.toResponse(require(p.getId()));
  }

  @Override
  public ParticipantDtos.ParticipantResponse patch(final UUID id,
                                                   final ParticipantDtos.ParticipantPatchRequest request) {
    require(id);
    if (request.name() != null) {
      mapper.updateName(id, request.name());
    }
    if (request.role() != null) {
      mapper.updateRole(id, request.role());
    }
    if (request.emailGate() != null) {
      mapper.updateEmailGate(id, request.emailGate());
    }
    return ParticipantDtoMapper.toResponse(require(id));
  }

  @Override
  public void delete(final UUID id) {
    require(id);
    mapper.deleteById(id);
  }

  private Participant require(final UUID id) {
    return mapper.findById(id).orElseThrow(() -> new ParticipantNotFoundException(id));
  }
}
