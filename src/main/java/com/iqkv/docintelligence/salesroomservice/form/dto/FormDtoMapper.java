package com.iqkv.docintelligence.salesroomservice.form.dto;

import java.util.UUID;

import com.iqkv.docintelligence.salesroomservice.form.FormAnswer;

/**
 * Static translation between {@link FormAnswer} rows and {@link FormDtos} records.
 */
public final class FormDtoMapper {

  private FormDtoMapper() {
  }

  public static FormDtos.FormAnswerResponse toResponse(final FormAnswer a) {
    return new FormDtos.FormAnswerResponse(
        a.getId(), a.getBoardId(), a.getParticipantId(),
        a.getFieldKey(), a.getValue(), a.getAnsweredBy(),
        a.getCreatedAt(), a.getUpdatedAt());
  }

  public static FormAnswer toEntity(final UUID boardId,
                                     final FormDtos.FormAnswerSubmitRequest request) {
    final FormAnswer a = new FormAnswer();
    a.setId(UUID.randomUUID());
    a.setBoardId(boardId);
    a.setParticipantId(request.participantId());
    a.setFieldKey(request.fieldKey());
    a.setValue(request.value());
    a.setAnsweredBy("PLANNER");
    return a;
  }
}
