package com.iqkv.docintelligence.salesroomservice.comment;

import java.util.UUID;

import com.iqkv.docintelligence.salesroomservice.shared.exception.ResourceNotFoundException;

/**
 * Thrown when a {@code salesroom_comments} row cannot be found.
 */
public class CommentNotFoundException extends ResourceNotFoundException {

  public CommentNotFoundException(final UUID id) {
    super("Comment not found: " + id);
  }
}
