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

package com.iqkv.docintelligence.salesroomservice.board;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

/**
 * MyBatis mapper for {@code salesroom_boards}. XML in {@code mappers/board/BoardMapper.xml}.
 */
@Mapper
public interface BoardMapper {

  void insert(Board board);

  Optional<Board> findById(@Param("id") UUID id);

  Optional<Board> findBySlug(@Param("slug") String slug);

  Optional<Board> findByShareToken(@Param("shareToken") String shareToken);

  List<Board> findByCreatedBy(@Param("createdBy") UUID createdBy,
                              @Param("status") String status,
                              @Param("limit") int limit,
                              @Param("offset") int offset);

  long countByCreatedBy(@Param("createdBy") UUID createdBy, @Param("status") String status);

  /** Lists every board in the active tenant schema. */
  List<Board> findAll(@Param("status") String status,
                      @Param("limit") int limit,
                      @Param("offset") int offset);

  long countByStatus(@Param("status") String status);

  /** Lists the boards in the active tenant schema that feature the given catalog venue. */
  List<Board> findByVenueId(@Param("venueId") UUID venueId,
                            @Param("status") String status,
                            @Param("limit") int limit,
                            @Param("offset") int offset);

  long countByVenueId(@Param("venueId") UUID venueId, @Param("status") String status);

  void updateTitle(@Param("id") UUID id, @Param("title") String title);

  void updateStatus(@Param("id") UUID id, @Param("status") String status);

  void updateEventContext(@Param("id") UUID id, @Param("eventContext") String eventContext);

  void updateBranding(@Param("id") UUID id, @Param("branding") String branding);

  void updateFormFields(@Param("id") UUID id, @Param("formFields") String formFields);

  void updateSelectedVenueId(@Param("id") UUID id, @Param("selectedVenueId") UUID selectedVenueId);

  void updateShareToken(@Param("id") UUID id, @Param("shareToken") String shareToken);

  void updateSharedAt(@Param("id") UUID id);

  void updateApprovedAt(@Param("id") UUID id);

  void deleteById(@Param("id") UUID id);
}
