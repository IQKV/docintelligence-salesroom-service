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

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.HexFormat;
import java.util.UUID;

import com.iqkv.docintelligence.salesroomservice.approval.Approval;

/**
 * Static translation between {@link Approval} rows and {@link ApprovalDtos} records.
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

  public static Approval toEntity(final UUID boardId,
                                  final ApprovalDtos.ApprovalCreateRequest request) {
    final Approval a = new Approval();
    a.setId(UUID.randomUUID());
    a.setBoardId(boardId);
    a.setParticipantId(request.participantId());
    a.setApprovedVenueId(request.approvedVenueId());
    a.setSnapshot(request.snapshot());
    a.setContentHash(sha256(request.snapshot()));
    a.setApproverName(request.approverName());
    return a;
  }

  private static String sha256(final String input) {
    try {
      final MessageDigest digest = MessageDigest.getInstance("SHA-256");
      final byte[] hash = digest.digest(input.getBytes(StandardCharsets.UTF_8));
      return HexFormat.of().formatHex(hash);
    } catch (final NoSuchAlgorithmException e) {
      throw new IllegalStateException("SHA-256 not available", e);
    }
  }
}
