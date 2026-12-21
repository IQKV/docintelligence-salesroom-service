package com.iqkv.docintelligence.salesroomservice.activity;

import java.util.List;
import java.util.UUID;

import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

/**
 * MyBatis mapper for {@code salesroom_activity}. XML in {@code mappers/activity/ActivityMapper.xml}.
 * Append-only — no update or delete by id.
 */
@Mapper
public interface ActivityMapper {

  void insert(ActivityEntry entry);

  List<ActivityEntry> findByBoardId(@Param("boardId") UUID boardId,
                                    @Param("eventType") String eventType,
                                    @Param("limit") int limit,
                                    @Param("offset") int offset);

  long countByBoardId(@Param("boardId") UUID boardId, @Param("eventType") String eventType);
}
