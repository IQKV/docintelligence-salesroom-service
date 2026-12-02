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

import com.iqkv.docintelligence.salesroomservice.form.dto.FormDtos;

/**
 * Use cases over {@code salesroom_form_answers}.
 *
 * <p>Listing is open to any tenant member. Submitting and deleting require the caller to be
 * the board's creator, unless {@code canEditAny} is set. Answers resolve within the given
 * board; {@code answeredBy} is always PLANNER on this surface.
 */
public interface FormService {

  FormDtos.FormAnswerListResponse listByBoard(UUID boardId);

  FormDtos.FormAnswerCountResponse countByBoard(UUID boardId);

  FormDtos.FormAnswerResponse submit(UUID boardId, FormDtos.FormAnswerSubmitRequest request,
                                      UUID actorId, boolean canEditAny);

  void delete(UUID boardId, UUID id, UUID actorId, boolean canEditAny);
}
