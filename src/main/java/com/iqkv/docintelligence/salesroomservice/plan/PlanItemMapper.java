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

package com.iqkv.docintelligence.salesroomservice.plan;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

/**
 * MyBatis mapper for {@code salesroom_plan_items}. XML in {@code mappers/plan/PlanItemMapper.xml}.
 */
@Mapper
public interface PlanItemMapper {

  void insert(PlanItem item);

  /** Resolves a plan item strictly within the given board. */
  Optional<PlanItem> findByBoardIdAndId(@Param("boardId") UUID boardId,
                                        @Param("id") UUID id);

  List<PlanItem> findByBoardId(@Param("boardId") UUID boardId);

  long countByBoardId(@Param("boardId") UUID boardId);

  void updateTitle(@Param("id") UUID id, @Param("title") String title);

  void updateOwnerSide(@Param("id") UUID id, @Param("ownerSide") String ownerSide);

  void updateDueDate(@Param("id") UUID id, @Param("dueDate") LocalDate dueDate);

  void updateDone(@Param("id") UUID id, @Param("done") boolean done);

  void updatePosition(@Param("id") UUID id, @Param("position") int position);

  void deleteById(@Param("id") UUID id);

  void deleteByBoardId(@Param("boardId") UUID boardId);
}
