package com.iqkv.docintelligence.salesroomservice.approval;

import java.util.UUID;

import com.iqkv.docintelligence.salesroomservice.approval.dto.ApprovalDtos;

/**
 * Use cases over {@code salesroom_approvals}.
 *
 * <p>An approval is written exactly once per board. The content snapshot is assembled by
 * the service from live board, venue and participant data — never accepted from the
 * caller — and hashed with SHA-256, so the record cannot be forged.
 */
public interface ApprovalService {

  /**
   * Returns the approval record for the given board.
   *
   * @throws ApprovalNotFoundException when the board has not been approved yet
   */
  ApprovalDtos.ApprovalResponse getByBoard(UUID boardId);

  /**
   * Records the client approval: builds and freezes the snapshot, flips the board status
   * to {@code APPROVED}, stamps {@code approved_at} and {@code selected_venue_id}.
   *
   * @throws com.iqkv.docintelligence.salesroomservice.shared.exception.BadRequestException
   *     when the board is already approved, or the participant or venue does not belong
   *     to the board
   */
  ApprovalDtos.ApprovalResponse approve(UUID boardId, ApprovalDtos.ApprovalCreateRequest request,
                                         UUID actorId, boolean canEditAny);
}
