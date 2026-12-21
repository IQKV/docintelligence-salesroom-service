package com.iqkv.docintelligence.salesroomservice.comment.dto;

import java.util.UUID;

import com.iqkv.docintelligence.salesroomservice.comment.Comment;

/**
 * Static translation between {@link Comment} rows and {@link CommentDtos} records.
 *
 * <p>Entities are built with the caller's identity: {@code authorSide} is always PLANNER
 * on this surface (client-side comments arrive via the public microsite later) and
 * {@code authorUserId} is the JWT user_id of the posting planner.
 */
public final class CommentDtoMapper {

  private CommentDtoMapper() {
  }

  public static CommentDtos.CommentResponse toResponse(final Comment c) {
    return new CommentDtos.CommentResponse(
        c.getId(), c.getBoardId(), c.getBoardVenueId(), c.getParticipantId(),
        c.getAuthorUserId(), c.getAuthorSide(), c.isInternal(), c.getBody(),
        c.getCreatedAt(), c.getUpdatedAt());
  }

  public static Comment toEntity(final UUID boardId, final UUID authorUserId,
                                 final CommentDtos.CommentCreateRequest request) {
    final Comment c = new Comment();
    c.setId(UUID.randomUUID());
    c.setBoardId(boardId);
    c.setBoardVenueId(request.boardVenueId());
    c.setAuthorUserId(authorUserId);
    c.setAuthorSide("PLANNER");
    c.setInternal(request.internal() != null && request.internal());
    c.setBody(request.body());
    return c;
  }
}
