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
