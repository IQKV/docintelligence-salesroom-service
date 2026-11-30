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

package com.iqkv.docintelligence.salesroomservice.comment;

import java.util.UUID;

import com.iqkv.docintelligence.salesroomservice.comment.dto.CommentDtoMapper;
import com.iqkv.docintelligence.salesroomservice.comment.dto.CommentDtos;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * Use cases over {@code salesroom_comments}, backed by {@link CommentMapper}.
 */
@Service
@Transactional
public class CommentServiceImpl implements CommentService {

  private final CommentMapper mapper;

  public CommentServiceImpl(final CommentMapper mapper) {
    this.mapper = mapper;
  }

  @Override
  @Transactional(readOnly = true)
  public CommentDtos.CommentListResponse listByBoard(final UUID boardId,
                                                     final boolean includeInternal) {
    return new CommentDtos.CommentListResponse(
        mapper.findByBoardId(boardId, includeInternal).stream()
            .map(CommentDtoMapper::toResponse).toList());
  }

  @Override
  @Transactional(readOnly = true)
  public CommentDtos.CommentListResponse listByBoardVenue(final UUID boardVenueId,
                                                          final boolean includeInternal) {
    return new CommentDtos.CommentListResponse(
        mapper.findByBoardVenueId(boardVenueId, includeInternal).stream()
            .map(CommentDtoMapper::toResponse).toList());
  }

  @Override
  @Transactional(readOnly = true)
  public CommentDtos.CommentResponse getById(final UUID id) {
    return CommentDtoMapper.toResponse(require(id));
  }

  @Override
  public CommentDtos.CommentResponse create(final CommentDtos.CommentCreateRequest request) {
    final Comment c = CommentDtoMapper.toEntity(request);
    mapper.insert(c);
    return CommentDtoMapper.toResponse(require(c.getId()));
  }

  @Override
  public CommentDtos.CommentResponse updateBody(final UUID id,
                                                final CommentDtos.CommentUpdateBodyRequest request) {
    require(id);
    mapper.updateBody(id, request.body());
    return CommentDtoMapper.toResponse(require(id));
  }

  @Override
  public void delete(final UUID id) {
    require(id);
    mapper.deleteById(id);
  }

  private Comment require(final UUID id) {
    return mapper.findById(id).orElseThrow(() -> new CommentNotFoundException(id));
  }
}
