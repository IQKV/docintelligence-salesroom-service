package com.iqkv.docintelligence.salesroomservice.selection.dto;

import java.util.UUID;

import com.iqkv.docintelligence.salesroomservice.selection.Selection;

/**
 * Static translation between {@link Selection} rows and {@link SelectionDtos} records.
 */
public final class SelectionDtoMapper {

  private SelectionDtoMapper() {
  }

  public static SelectionDtos.SelectionResponse toResponse(final Selection s) {
    return new SelectionDtos.SelectionResponse(
        s.getId(), s.getBoardId(), s.getBoardVenueId(), s.getParticipantId(),
        s.getState(), s.getCreatedAt(), s.getUpdatedAt());
  }

  public static Selection toEntity(final UUID boardId,
                                   final SelectionDtos.SelectionUpsertRequest request) {
    final Selection s = new Selection();
    s.setId(UUID.randomUUID());
    s.setBoardId(boardId);
    s.setBoardVenueId(request.boardVenueId());
    s.setParticipantId(request.participantId());
    s.setState(request.state());
    return s;
  }
}
