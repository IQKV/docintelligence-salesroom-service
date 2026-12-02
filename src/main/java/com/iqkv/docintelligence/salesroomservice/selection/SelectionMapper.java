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

package com.iqkv.docintelligence.salesroomservice.selection;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

/**
 * MyBatis mapper for {@code salesroom_selections}. XML in {@code mappers/selection/SelectionMapper.xml}.
 */
@Mapper
public interface SelectionMapper {

  void upsert(Selection selection);

  Optional<Selection> findById(@Param("id") UUID id);

  /** One participant's state for one board venue — used to read back the upserted row. */
  Optional<Selection> findByParticipantAndBoardVenue(@Param("participantId") UUID participantId,
                                                     @Param("boardVenueId") UUID boardVenueId);

  List<Selection> findByBoardId(@Param("boardId") UUID boardId);

  long countByBoardId(@Param("boardId") UUID boardId);

  List<Selection> findByBoardVenueId(@Param("boardVenueId") UUID boardVenueId);

  void deleteByBoardId(@Param("boardId") UUID boardId);
}
