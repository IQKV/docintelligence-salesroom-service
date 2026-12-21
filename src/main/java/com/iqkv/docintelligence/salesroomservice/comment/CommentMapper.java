package com.iqkv.docintelligence.salesroomservice.comment;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

/**
 * MyBatis mapper for {@code salesroom_comments}. XML in {@code mappers/comment/CommentMapper.xml}.
 */
@Mapper
public interface CommentMapper {

  void insert(Comment comment);

  /** Resolves a comment strictly within the given board. */
  Optional<Comment> findByBoardIdAndId(@Param("boardId") UUID boardId,
                                        @Param("id") UUID id);

  List<Comment> findByBoardId(@Param("boardId") UUID boardId,
                              @Param("includeInternal") boolean includeInternal);

  long countByBoardId(@Param("boardId") UUID boardId,
                      @Param("includeInternal") boolean includeInternal);

  List<Comment> findByBoardVenueId(@Param("boardVenueId") UUID boardVenueId,
                                   @Param("includeInternal") boolean includeInternal);

  long countByBoardVenueId(@Param("boardId") UUID boardId,
                           @Param("boardVenueId") UUID boardVenueId,
                           @Param("includeInternal") boolean includeInternal);

  void updateBody(@Param("id") UUID id, @Param("body") String body);

  void deleteById(@Param("id") UUID id);

  void deleteByBoardId(@Param("boardId") UUID boardId);
}
