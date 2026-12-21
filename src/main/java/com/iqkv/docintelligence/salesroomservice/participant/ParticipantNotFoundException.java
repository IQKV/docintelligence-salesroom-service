package com.iqkv.docintelligence.salesroomservice.participant;

import java.util.UUID;

import com.iqkv.docintelligence.salesroomservice.shared.exception.ResourceNotFoundException;

/**
 * Thrown when a {@code salesroom_participants} row cannot be found.
 */
public class ParticipantNotFoundException extends ResourceNotFoundException {

  public ParticipantNotFoundException(final UUID id) {
    super("Participant not found: " + id);
  }
}
