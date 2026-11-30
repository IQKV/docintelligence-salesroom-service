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

package com.iqkv.docintelligence.salesroomservice.form;

import java.util.UUID;

import com.iqkv.docintelligence.salesroomservice.form.dto.FormDtoMapper;
import com.iqkv.docintelligence.salesroomservice.form.dto.FormDtos;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * Use cases over {@code salesroom_form_answers}, backed by {@link FormAnswerMapper}.
 */
@Service
@Transactional
public class FormServiceImpl implements FormService {

  private final FormAnswerMapper mapper;

  public FormServiceImpl(final FormAnswerMapper mapper) {
    this.mapper = mapper;
  }

  @Override
  @Transactional(readOnly = true)
  public FormDtos.FormAnswerListResponse listByBoard(final UUID boardId) {
    return new FormDtos.FormAnswerListResponse(
        mapper.findByBoardId(boardId).stream().map(FormDtoMapper::toResponse).toList());
  }

  @Override
  @Transactional(readOnly = true)
  public FormDtos.FormAnswerResponse getById(final UUID id) {
    return FormDtoMapper.toResponse(require(id));
  }

  @Override
  public FormDtos.FormAnswerResponse submit(final FormDtos.FormAnswerSubmitRequest request) {
    final FormAnswer answer = FormDtoMapper.toEntity(request);
    mapper.upsert(answer);
    // Re-fetch by (boardId, fieldKey) to get the row whether inserted or updated.
    final FormAnswer persisted = mapper.findByBoardIdAndFieldKey(request.boardId(), request.fieldKey())
        .orElseThrow(() -> new FormAnswerNotFoundException(answer.getId()));
    return FormDtoMapper.toResponse(persisted);
  }

  @Override
  public void delete(final UUID id) {
    require(id);
    mapper.deleteById(id);
  }

  private FormAnswer require(final UUID id) {
    return mapper.findById(id).orElseThrow(() -> new FormAnswerNotFoundException(id));
  }
}
