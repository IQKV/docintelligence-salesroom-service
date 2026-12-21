package com.iqkv.docintelligence.salesroomservice.plan;

import java.util.UUID;

import com.iqkv.docintelligence.salesroomservice.shared.exception.ResourceNotFoundException;

/**
 * Thrown when a {@code salesroom_plan_items} row cannot be found.
 */
public class PlanItemNotFoundException extends ResourceNotFoundException {

  public PlanItemNotFoundException(final UUID id) {
    super("Plan item not found: " + id);
  }
}
