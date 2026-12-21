package com.iqkv.docintelligence.salesroomservice.approval.dto;

import com.iqkv.docintelligence.salesroomservice.approval.Approval;

/**
 * Static translation between {@link Approval} rows and {@link ApprovalDtos} records.
 * The entity itself is built by the service — the snapshot and hash are never trusted
 * from the request.
 */
public final class ApprovalDtoMapper {

  private ApprovalDtoMapper() {
  }

  public static ApprovalDtos.ApprovalResponse toResponse(final Approval a) {
    return new ApprovalDtos.ApprovalResponse(
        a.getId(),
        a.getBoardId(),
        a.getParticipantId(),
        a.getApprovedVenueId(),
        a.getContentHash(),
        a.getSnapshot(),
        a.getApproverName(),
        a.getCreatedAt());
  }

  /**
   * Creates an {@link Approval} entity from the caller-supplied ids.
   * The service is responsible for filling {@code snapshot}, {@code contentHash}, and
   * {@code approverName} before persisting.
   */
  public static Approval toEntity(final java.util.UUID boardId,
                                  final ApprovalDtos.ApprovalCreateRequest request) {
    final var approval = new Approval();
    approval.setId(java.util.UUID.randomUUID());
    approval.setBoardId(boardId);
    approval.setParticipantId(request.participantId());
    approval.setApprovedVenueId(request.approvedVenueId());
    return approval;
  }
}
