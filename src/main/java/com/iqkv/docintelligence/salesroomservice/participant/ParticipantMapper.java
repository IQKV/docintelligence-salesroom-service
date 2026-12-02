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

import java.util.List;
import java.util.Optional;
import java.util.UUID;

import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

/**
 * MyBatis mapper for {@code salesroom_participants}. XML in {@code mappers/participant/ParticipantMapper.xml}.
 */
@Mapper
public interface ParticipantMapper {

  void insert(Participant participant);

  /** Resolves a participant strictly within the given board. */
  Optional<Participant> findByBoardIdAndId(@Param("boardId") UUID boardId,
                                          @Param("id") UUID id);

  List<Participant> findByBoardId(@Param("boardId") UUID boardId);

  long countByBoardId(@Param("boardId") UUID boardId);

  Optional<Participant> findByBoardIdAndEmail(@Param("boardId") UUID boardId,
                                              @Param("email") String email);

  void updateName(@Param("id") UUID id, @Param("name") String name);

  void updateRole(@Param("id") UUID id, @Param("role") String role);

  void updateEmailGate(@Param("id") UUID id, @Param("emailGate") boolean emailGate);

  void updateOpenedAt(@Param("id") UUID id);

  void deleteById(@Param("id") UUID id);

  void deleteByBoardId(@Param("boardId") UUID boardId);
}
