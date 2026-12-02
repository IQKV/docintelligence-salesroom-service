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

package com.iqkv.docintelligence.salesroomservice.board;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

/**
 * MyBatis mapper for {@code salesroom_board_venues}. XML in {@code mappers/board/BoardVenueMapper.xml}.
 */
@Mapper
public interface BoardVenueMapper {

  void insert(BoardVenue boardVenue);

  List<BoardVenue> findByBoardId(@Param("boardId") UUID boardId);

  long countByBoardId(@Param("boardId") UUID boardId);

  /** Resolves a board venue strictly within the given board. */
  Optional<BoardVenue> findByBoardIdAndId(@Param("boardId") UUID boardId,
                                          @Param("id") UUID id);

  Optional<BoardVenue> findByBoardIdAndVenueId(@Param("boardId") UUID boardId,
                                               @Param("venueId") UUID venueId);

  void updateAnnotation(@Param("id") UUID id, @Param("annotation") String annotation);

  void updateOptions(@Param("id") UUID id, @Param("options") String options);

  void updateMedia(@Param("id") UUID id, @Param("media") String media);

  void updatePosition(@Param("id") UUID id, @Param("position") int position);

  void updateVenueSnapshot(@Param("id") UUID id, @Param("venueSnapshot") String venueSnapshot);

  void deleteById(@Param("id") UUID id);

  void deleteByBoardId(@Param("boardId") UUID boardId);
}
