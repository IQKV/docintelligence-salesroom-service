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
