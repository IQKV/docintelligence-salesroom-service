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
