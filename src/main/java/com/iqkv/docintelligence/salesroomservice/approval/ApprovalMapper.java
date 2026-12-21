package com.iqkv.docintelligence.salesroomservice.approval;

import java.util.Optional;
import java.util.UUID;

import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

/**
 * MyBatis mapper for {@code salesroom_approvals}. XML in {@code mappers/approval/ApprovalMapper.xml}.
 * Insert-only — rows are never updated or deleted individually.
 */
@Mapper
public interface ApprovalMapper {

  void insert(Approval approval);

  Optional<Approval> findByBoardId(@Param("boardId") UUID boardId);
}
