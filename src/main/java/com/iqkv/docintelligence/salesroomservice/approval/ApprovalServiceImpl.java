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

package com.iqkv.docintelligence.salesroomservice.approval;

import java.util.UUID;

import com.iqkv.docintelligence.salesroomservice.approval.dto.ApprovalDtoMapper;
import com.iqkv.docintelligence.salesroomservice.approval.dto.ApprovalDtos;
import com.iqkv.docintelligence.salesroomservice.board.BoardMapper;
import com.iqkv.docintelligence.salesroomservice.shared.exception.BadRequestException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * Use cases over {@code salesroom_approvals}, backed by {@link ApprovalMapper}.
 *
 * <p>On approval the service also flips {@code salesroom_boards.status} to {@code APPROVED}
 * and stamps {@code approved_at} via {@link BoardMapper}.
 */
@Service
@Transactional
public class ApprovalServiceImpl implements ApprovalService {

  private final ApprovalMapper approvalMapper;
  private final BoardMapper boardMapper;

  public ApprovalServiceImpl(final ApprovalMapper approvalMapper, final BoardMapper boardMapper) {
    this.approvalMapper = approvalMapper;
    this.boardMapper = boardMapper;
  }

  @Override
  @Transactional(readOnly = true)
  public ApprovalDtos.ApprovalResponse getByBoard(final UUID boardId) {
    return ApprovalDtoMapper.toResponse(require(boardId));
  }

  @Override
  public ApprovalDtos.ApprovalResponse approve(final UUID boardId,
                                                final ApprovalDtos.ApprovalCreateRequest request) {
    if (approvalMapper.findByBoardId(boardId).isPresent()) {
      throw new BadRequestException("Board " + boardId + " has already been approved.");
    }
    final Approval approval = ApprovalDtoMapper.toEntity(boardId, request);
    approvalMapper.insert(approval);
    boardMapper.updateStatus(boardId, "APPROVED");
    boardMapper.updateApprovedAt(boardId);
    boardMapper.updateSelectedVenueId(boardId, request.approvedVenueId());
    return ApprovalDtoMapper.toResponse(require(boardId));
  }

  private Approval require(final UUID boardId) {
    return approvalMapper.findByBoardId(boardId)
        .orElseThrow(() -> new ApprovalNotFoundException(boardId));
  }
}
