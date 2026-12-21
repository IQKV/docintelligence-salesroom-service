package com.iqkv.docintelligence.salesroomservice.board;

import java.util.UUID;

import com.iqkv.docintelligence.salesroomservice.shared.exception.ResourceNotFoundException;

/**
 * Thrown when a {@code salesroom_boards} row cannot be found.
 */
public class BoardNotFoundException extends ResourceNotFoundException {

  public BoardNotFoundException(final UUID id) {
    super("Salesroom board not found: " + id);
  }

  public BoardNotFoundException(final String slug) {
    super("Salesroom board not found: " + slug);
  }
}
