package com.iqkv.docintelligence.salesroomservice.comment;

import java.util.UUID;

import com.iqkv.docintelligence.salesroomservice.comment.dto.CommentDtos;

/**
 * Use cases over {@code salesroom_comments}.
 *
 * <p>Listing is open to any tenant member; internal comments only to privileged callers.
 * Posting, updating and deleting require the caller to be the board's creator (or the
 * comment's author for body updates), unless {@code canEditAny} is set.
 */
public interface CommentService {

  /**
   * @param boardVenueId  optional venue filter; must belong to the board when set
   * @param includeInternal when {@code true}, internal comments are included
   */
  CommentDtos.CommentListResponse listByBoard(UUID boardId, UUID boardVenueId,
                                              boolean includeInternal);

  CommentDtos.CommentCountResponse countByBoard(UUID boardId, UUID boardVenueId,
                                                boolean includeInternal);

  CommentDtos.CommentResponse create(UUID boardId, CommentDtos.CommentCreateRequest request,
                                     UUID actorId, boolean canEditAny);

  CommentDtos.CommentResponse updateBody(UUID boardId, UUID id,
                                         CommentDtos.CommentUpdateBodyRequest request,
                                         UUID actorId, boolean canEditAny);

  void delete(UUID boardId, UUID id, UUID actorId, boolean canEditAny);
}
