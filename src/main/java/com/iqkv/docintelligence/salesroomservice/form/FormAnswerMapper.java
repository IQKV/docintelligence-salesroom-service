package com.iqkv.docintelligence.salesroomservice.form;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

/**
 * MyBatis mapper for {@code salesroom_form_answers}. XML in {@code mappers/form/FormAnswerMapper.xml}.
 */
@Mapper
public interface FormAnswerMapper {

  /**
   * Upsert keyed on {@code (board_id, field_key)} — one answer per field.
   */
  void upsert(FormAnswer answer);

  /** Resolves an answer strictly within the given board. */
  Optional<FormAnswer> findByBoardIdAndId(@Param("boardId") UUID boardId,
                                          @Param("id") UUID id);

  List<FormAnswer> findByBoardId(@Param("boardId") UUID boardId);

  long countByBoardId(@Param("boardId") UUID boardId);

  Optional<FormAnswer> findByBoardIdAndFieldKey(@Param("boardId") UUID boardId,
                                                @Param("fieldKey") String fieldKey);

  void deleteById(@Param("id") UUID id);

  void deleteByBoardId(@Param("boardId") UUID boardId);
}
