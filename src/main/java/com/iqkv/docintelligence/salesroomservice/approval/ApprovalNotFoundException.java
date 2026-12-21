package com.iqkv.docintelligence.salesroomservice.approval;

import java.util.UUID;

import com.iqkv.docintelligence.salesroomservice.shared.exception.ResourceNotFoundException;

/**
 * Thrown when no approval record exists for a board.
 */
public class ApprovalNotFoundException extends ResourceNotFoundException {

  public ApprovalNotFoundException(final UUID boardId) {
    super("No approval found for board: " + boardId);
  }
}
