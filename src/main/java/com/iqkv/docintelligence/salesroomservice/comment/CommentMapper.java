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

package com.iqkv.docintelligence.salesroomservice.comment;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

/**
 * MyBatis mapper for {@code salesroom_comments}. XML in {@code mappers/comment/CommentMapper.xml}.
 */
@Mapper
public interface CommentMapper {

  void insert(Comment comment);

  /** Resolves a comment strictly within the given board. */
  Optional<Comment> findByBoardIdAndId(@Param("boardId") UUID boardId,
                                        @Param("id") UUID id);

  List<Comment> findByBoardId(@Param("boardId") UUID boardId,
                              @Param("includeInternal") boolean includeInternal);

  long countByBoardId(@Param("boardId") UUID boardId,
                      @Param("includeInternal") boolean includeInternal);

  List<Comment> findByBoardVenueId(@Param("boardVenueId") UUID boardVenueId,
                                   @Param("includeInternal") boolean includeInternal);

  long countByBoardVenueId(@Param("boardId") UUID boardId,
                           @Param("boardVenueId") UUID boardVenueId,
                           @Param("includeInternal") boolean includeInternal);

  void updateBody(@Param("id") UUID id, @Param("body") String body);

  void deleteById(@Param("id") UUID id);

  void deleteByBoardId(@Param("boardId") UUID boardId);
}
