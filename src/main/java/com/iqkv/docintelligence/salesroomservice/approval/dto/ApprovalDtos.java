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
