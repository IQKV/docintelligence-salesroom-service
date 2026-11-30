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

import java.util.UUID;

import com.iqkv.docintelligence.salesroomservice.comment.dto.CommentDtos;

/**
 * Use cases over {@code salesroom_comments}.
 */
public interface CommentService {

  /**
   * @param includeInternal when {@code true}, internal (planner-only) comments are included
   */
  CommentDtos.CommentListResponse listByBoard(UUID boardId, boolean includeInternal);

  /**
   * @param includeInternal when {@code true}, internal comments are included
   */
  CommentDtos.CommentListResponse listByBoardVenue(UUID boardVenueId, boolean includeInternal);

  CommentDtos.CommentResponse getById(UUID id);

  CommentDtos.CommentResponse create(CommentDtos.CommentCreateRequest request);

  CommentDtos.CommentResponse updateBody(UUID id, CommentDtos.CommentUpdateBodyRequest request);

  void delete(UUID id);
}
