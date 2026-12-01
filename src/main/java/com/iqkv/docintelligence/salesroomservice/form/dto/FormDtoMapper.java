/*
 * Copyright 2026 iQKV Foundation Team.
 *
 * Licensed under the Apache License, Version 2.0 (the "License");
 * you may not use this file except in compliance with the License.
 * You may obtain a copy of the License at
 *
 *     http://www.apache.org/licenses/LICENSE-2.0
 *
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS,
 * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 * See the License for the specific language governing permissions and
 * limitations under the License.
 */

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
