package com.iqkv.docintelligence.salesroomservice.participant;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

/**
 * MyBatis mapper for {@code salesroom_participants}. XML in {@code mappers/participant/ParticipantMapper.xml}.
 */
@Mapper
public interface ParticipantMapper {

  void insert(Participant participant);

  /** Resolves a participant strictly within the given board. */
  Optional<Participant> findByBoardIdAndId(@Param("boardId") UUID boardId,
                                          @Param("id") UUID id);

  List<Participant> findByBoardId(@Param("boardId") UUID boardId);

  long countByBoardId(@Param("boardId") UUID boardId);

  Optional<Participant> findByBoardIdAndEmail(@Param("boardId") UUID boardId,
                                              @Param("email") String email);

  void updateName(@Param("id") UUID id, @Param("name") String name);

  void updateRole(@Param("id") UUID id, @Param("role") String role);

  void updateEmailGate(@Param("id") UUID id, @Param("emailGate") boolean emailGate);

  void updateOpenedAt(@Param("id") UUID id);

  void deleteById(@Param("id") UUID id);

  void deleteByBoardId(@Param("boardId") UUID boardId);
}
