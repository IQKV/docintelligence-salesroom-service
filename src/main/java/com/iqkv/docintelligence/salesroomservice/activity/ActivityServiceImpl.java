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

package com.iqkv.docintelligence.salesroomservice.activity;

import java.util.UUID;

import com.iqkv.docintelligence.salesroomservice.activity.dto.ActivityDtoMapper;
import com.iqkv.docintelligence.salesroomservice.activity.dto.ActivityDtos;
import com.iqkv.docintelligence.salesroomservice.board.BoardMapper;
import com.iqkv.docintelligence.salesroomservice.board.BoardNotFoundException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * Use cases over {@code salesroom_activity}, backed by {@link ActivityMapper}.
 */
@Service
@Transactional
public class ActivityServiceImpl implements ActivityService {

  private static final int MAX_PAGE_SIZE = 200;

  private final ActivityMapper mapper;
  private final BoardMapper boardMapper;

  public ActivityServiceImpl(final ActivityMapper mapper, final BoardMapper boardMapper) {
    this.mapper = mapper;
    this.boardMapper = boardMapper;
  }

  @Override
  @Transactional(readOnly = true)
  public ActivityDtos.ActivityFeedResponse listByBoard(final UUID boardId, final String eventType,
                                                       int limit, final int offset) {
    limit = Math.min(Math.max(limit, 1), MAX_PAGE_SIZE);
    final var items = mapper.findByBoardId(boardId, eventType, limit, offset);
    final long total = mapper.countByBoardId(boardId, eventType);
    return new ActivityDtos.ActivityFeedResponse(
        items.stream().map(ActivityDtoMapper::toResponse).toList(), total);
  }

  @Override
  @Transactional(readOnly = true)
  public ActivityDtos.ActivityCountResponse countByBoard(final UUID boardId,
                                                         final String eventType) {
    boardMapper.findById(boardId)
        .orElseThrow(() -> new BoardNotFoundException(boardId));
    return new ActivityDtos.ActivityCountResponse(
        boardId, eventType, mapper.countByBoardId(boardId, eventType));
  }

  @Override
  public ActivityDtos.ActivityEntryResponse record(final ActivityDtos.ActivityRecordRequest request) {
    final ActivityEntry entry = ActivityDtoMapper.toEntity(request);
    mapper.insert(entry);
    return ActivityDtoMapper.toResponse(entry);
  }
}
