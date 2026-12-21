package com.iqkv.docintelligence.salesroomservice.board;

import java.util.UUID;

import com.iqkv.docintelligence.salesroomservice.shared.exception.ResourceNotFoundException;

/**
 * Thrown when a {@code salesroom_board_venues} row cannot be found.
 */
public class BoardVenueNotFoundException extends ResourceNotFoundException {

  public BoardVenueNotFoundException(final UUID id) {
    super("Salesroom board venue not found: " + id);
  }
}
