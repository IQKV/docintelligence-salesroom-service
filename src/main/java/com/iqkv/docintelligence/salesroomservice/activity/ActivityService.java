package com.iqkv.docintelligence.salesroomservice.activity;

import java.util.UUID;

import com.iqkv.docintelligence.salesroomservice.activity.dto.ActivityDtos;

/**
 * Use cases over {@code salesroom_activity}. Append-only.
 */
public interface ActivityService {

  ActivityDtos.ActivityFeedResponse listByBoard(UUID boardId, String eventType, int limit, int offset);

  ActivityDtos.ActivityCountResponse countByBoard(UUID boardId, String eventType);

  /**
   * Records one activity event. Called by other slices as well as the REST surface.
   */
  ActivityDtos.ActivityEntryResponse record(ActivityDtos.ActivityRecordRequest request);
}
