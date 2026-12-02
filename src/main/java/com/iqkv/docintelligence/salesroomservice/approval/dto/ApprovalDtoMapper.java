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
