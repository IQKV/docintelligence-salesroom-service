package com.iqkv.docintelligence.salesroomservice.board;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

/**
 * MyBatis mapper for {@code salesroom_board_venues}. XML in {@code mappers/board/BoardVenueMapper.xml}.
 */
@Mapper
public interface BoardVenueMapper {

  void insert(BoardVenue boardVenue);

  List<BoardVenue> findByBoardId(@Param("boardId") UUID boardId);

  long countByBoardId(@Param("boardId") UUID boardId);

  /** Resolves a board venue strictly within the given board. */
  Optional<BoardVenue> findByBoardIdAndId(@Param("boardId") UUID boardId,
                                          @Param("id") UUID id);

  Optional<BoardVenue> findByBoardIdAndVenueId(@Param("boardId") UUID boardId,
                                               @Param("venueId") UUID venueId);

  void updateAnnotation(@Param("id") UUID id, @Param("annotation") String annotation);

  void updateOptions(@Param("id") UUID id, @Param("options") String options);

  void updateMedia(@Param("id") UUID id, @Param("media") String media);

  void updatePosition(@Param("id") UUID id, @Param("position") int position);

  void updateVenueSnapshot(@Param("id") UUID id, @Param("venueSnapshot") String venueSnapshot);

  void deleteById(@Param("id") UUID id);

  void deleteByBoardId(@Param("boardId") UUID boardId);
}
