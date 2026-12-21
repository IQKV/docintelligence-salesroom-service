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
