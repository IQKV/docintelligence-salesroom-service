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

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.time.Instant;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.UUID;

import com.iqkv.docintelligence.salesroomservice.approval.dto.ApprovalDtoMapper;
import com.iqkv.docintelligence.salesroomservice.approval.dto.ApprovalDtos;
import com.iqkv.docintelligence.salesroomservice.board.Board;
import com.iqkv.docintelligence.salesroomservice.board.BoardMapper;
import com.iqkv.docintelligence.salesroomservice.board.BoardNotFoundException;
import com.iqkv.docintelligence.salesroomservice.board.BoardVenue;
import com.iqkv.docintelligence.salesroomservice.board.BoardVenueMapper;
import com.iqkv.docintelligence.salesroomservice.participant.Participant;
import com.iqkv.docintelligence.salesroomservice.participant.ParticipantMapper;
import com.iqkv.docintelligence.salesroomservice.shared.exception.BadRequestException;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import tools.jackson.databind.json.JsonMapper;

/**
 * Use cases over {@code salesroom_approvals}, backed by {@link ApprovalMapper}.
 *
 * <p>The approval snapshot is assembled here from live rows — board, its venues, its
 * participants — and the SHA-256 content hash is computed over that snapshot. Nothing
 * content-bearing is trusted from the request, so the immutable record is provable.
 */
@Service
@Transactional
public class ApprovalServiceImpl implements ApprovalService {

  private final ApprovalMapper approvalMapper;
  private final BoardMapper boardMapper;
  private final BoardVenueMapper boardVenueMapper;
  private final ParticipantMapper participantMapper;
  private final JsonMapper jsonMapper;

  public ApprovalServiceImpl(final ApprovalMapper approvalMapper, final BoardMapper boardMapper,
                             final BoardVenueMapper boardVenueMapper,
                             final ParticipantMapper participantMapper,
                             final JsonMapper jsonMapper) {
    this.approvalMapper = approvalMapper;
    this.boardMapper = boardMapper;
    this.boardVenueMapper = boardVenueMapper;
    this.participantMapper = participantMapper;
    this.jsonMapper = jsonMapper;
  }

  @Override
  @Transactional(readOnly = true)
  public ApprovalDtos.ApprovalResponse getByBoard(final UUID boardId) {
    return ApprovalDtoMapper.toResponse(require(boardId));
  }

  @Override
  public ApprovalDtos.ApprovalResponse approve(final UUID boardId,
                                                final ApprovalDtos.ApprovalCreateRequest request,
                                                final UUID actorId, final boolean canEditAny) {
    final Board board = boardMapper.findById(boardId)
        .orElseThrow(() -> new BoardNotFoundException(boardId));
    if (!canEditAny && !board.getCreatedBy().equals(actorId)) {
      throw new AccessDeniedException("Only the board creator may record an approval.");
    }
    if (approvalMapper.findByBoardId(boardId).isPresent()) {
      throw new BadRequestException("Board " + boardId + " has already been approved.");
    }
    if ("APPROVED".equals(board.getStatus()) || "ARCHIVED".equals(board.getStatus())) {
      throw new BadRequestException(
          "Board " + boardId + " is " + board.getStatus() + " and cannot be approved again.");
    }

    final Participant approver = participantMapper.findByBoardIdAndId(boardId, request.participantId())
        .orElseThrow(() -> new BadRequestException(
            "Participant " + request.participantId() + " is not part of board " + boardId + "."));
    final var boardVenues = boardVenueMapper.findByBoardId(boardId);
    final boolean venueOnBoard = boardVenues.stream()
        .anyMatch(bv -> request.approvedVenueId().equals(bv.getVenueId()));
    if (!venueOnBoard) {
      throw new BadRequestException(
          "Venue " + request.approvedVenueId() + " is not part of board " + boardId + ".");
    }

    final String snapshot = buildSnapshot(board, boardVenues,
        participantMapper.findByBoardId(boardId));
    final Approval approval = new Approval();
    approval.setId(UUID.randomUUID());
    approval.setBoardId(boardId);
    approval.setParticipantId(approver.getId());
    approval.setApprovedVenueId(request.approvedVenueId());
    approval.setSnapshot(snapshot);
    approval.setContentHash(sha256(snapshot));
    approval.setApproverName(approver.getName());
    approval.setCreatedAt(Instant.now());
    approvalMapper.insert(approval);

    boardMapper.updateStatus(boardId, "APPROVED");
    boardMapper.updateApprovedAt(boardId);
    boardMapper.updateSelectedVenueId(boardId, request.approvedVenueId());

    return ApprovalDtoMapper.toResponse(approval);
  }

  /** Assembles the frozen board snapshot. Annotation is planner-internal — excluded. */
  private String buildSnapshot(final Board board, final java.util.List<BoardVenue> venues,
                               final java.util.List<Participant> participants) {
    final Map<String, Object> boardNode = new LinkedHashMap<>();
    boardNode.put("id", board.getId().toString());
    boardNode.put("title", board.getTitle());
    boardNode.put("status", board.getStatus());
    boardNode.put("eventContext", board.getEventContext());
    boardNode.put("branding", board.getBranding());
    boardNode.put("formFields", board.getFormFields());

    boardNode.put("venues", venues.stream().map(bv -> {
      final Map<String, Object> venueNode = new LinkedHashMap<>();
      venueNode.put("boardVenueId", bv.getId().toString());
      venueNode.put("venueId", bv.getVenueId().toString());
      venueNode.put("venueSnapshot", bv.getVenueSnapshot());
      venueNode.put("options", bv.getOptions());
      venueNode.put("media", bv.getMedia());
      venueNode.put("position", bv.getPosition());
      return venueNode;
    }).toList());

    boardNode.put("participants", participants.stream().map(p -> {
      final Map<String, Object> participantNode = new LinkedHashMap<>();
      participantNode.put("id", p.getId().toString());
      participantNode.put("name", p.getName());
      participantNode.put("email", p.getEmail());
      participantNode.put("role", p.getRole());
      return participantNode;
    }).toList());

    return jsonMapper.writeValueAsString(boardNode);
  }

  private static String sha256(final String input) {
    try {
      final MessageDigest digest = MessageDigest.getInstance("SHA-256");
      return java.util.HexFormat.of()
          .formatHex(digest.digest(input.getBytes(StandardCharsets.UTF_8)));
    } catch (final NoSuchAlgorithmException e) {
      throw new IllegalStateException("SHA-256 not available", e);
    }
  }

  private Approval require(final UUID boardId) {
    return approvalMapper.findByBoardId(boardId)
        .orElseThrow(() -> new ApprovalNotFoundException(boardId));
  }
}
