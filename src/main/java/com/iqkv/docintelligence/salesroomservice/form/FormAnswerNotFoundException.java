package com.iqkv.docintelligence.salesroomservice.form;

import java.util.UUID;

import com.iqkv.docintelligence.salesroomservice.shared.exception.ResourceNotFoundException;

/**
 * Thrown when a {@code salesroom_form_answers} row cannot be found.
 */
public class FormAnswerNotFoundException extends ResourceNotFoundException {

  public FormAnswerNotFoundException(final UUID id) {
    super("Form answer not found: " + id);
  }
}
