package com.iqkv.docintelligence.salesroomservice.approval.dto;

import jakarta.validation.constraints.NotNull;
import java.time.Instant;
import java.util.UUID;

/**
 * Request and response records for the approval surface.
 */
public final class ApprovalDtos {

  private ApprovalDtos() {
  }

  /**
   * Full view of one {@code salesroom_approvals} row.
   * {@code snapshot} is the jsonb content the service froze at approval time.
   */
  public record ApprovalResponse(
      UUID id,
      UUID boardId,
      UUID participantId,
      UUID approvedVenueId,
      String contentHash,
      String snapshot,
      String approverName,
      Instant createdAt) {
  }

  /**
   * Payload for {@code POST /boards/{boardId}/approval}. Only the identities are
   * caller-supplied — the service builds the content snapshot from live board data and
   * computes the hash itself, so the record cannot be forged.
   */
  public record ApprovalCreateRequest(
      @NotNull UUID participantId,
      @NotNull UUID approvedVenueId) {
  }
}
