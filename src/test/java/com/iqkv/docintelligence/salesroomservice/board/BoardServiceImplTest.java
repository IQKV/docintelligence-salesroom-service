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

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.util.List;
import java.util.UUID;

import com.iqkv.docintelligence.salesroomservice.infrastructure.usage.SalesroomMetricKeys;
import com.iqkv.docintelligence.venue.MasterVenueMapper;
import com.iqkv.docintelligence.venue.VenueAssetMapper;
import com.iqkv.docintelligence.venue.VenueMapper;
import com.iqkv.docintelligence.venue.VenueSmartNoteMapper;
import com.iqkv.docintelligence.venue.VenueTextContentMapper;
import com.iqkv.foundation.entitlement.plan.PlanQuotaExceededException;
import com.iqkv.foundation.entitlement.plan.PlanQuotaGuard;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class BoardServiceImplTest {

  @Mock
  private BoardMapper boardMapper;

  @Mock
  private BoardVenueMapper boardVenueMapper;

  @Mock
  private VenueMapper venueMapper;

  @Mock
  private VenueAssetMapper venueAssetMapper;

  @Mock
  private VenueSmartNoteMapper venueSmartNoteMapper;

  @Mock
  private VenueTextContentMapper venueTextContentMapper;

  @Mock
  private MasterVenueMapper masterVenueMapper;

  @Mock
  private PlanQuotaGuard planQuotaGuard;

  private BoardServiceImpl service;

  @BeforeEach
  void setUp() {
    service = new BoardServiceImpl(boardMapper, boardVenueMapper, venueMapper, venueAssetMapper,
        venueSmartNoteMapper, venueTextContentMapper, masterVenueMapper, planQuotaGuard);
  }

  @Test
  @DisplayName("create fails fast when the tenant is at its plan's board quota")
  void createFailsFastWhenQuotaExceeded() {
    when(boardMapper.countByStatus(null)).thenReturn(3L);
    doThrow(new PlanQuotaExceededException(SalesroomMetricKeys.SALESROOM_BOARDS, 3L, 1L, 3L))
        .when(planQuotaGuard).require(any(), any(), anyLong(), anyLong());

    assertThatThrownBy(() -> service.create(null, UUID.randomUUID(), "basic"))
        .isInstanceOf(PlanQuotaExceededException.class);

    verify(planQuotaGuard).require("basic", SalesroomMetricKeys.SALESROOM_BOARDS, 3L, 1L);
    verify(boardMapper, never()).insert(any(Board.class));
  }

  @Test
  @DisplayName("listByVenue returns the boards featuring the venue with the tenant total")
  void listByVenueReturnsBoardsFeaturingTheVenue() {
    final var venueId = UUID.randomUUID();
    final var board = new Board();
    board.setId(UUID.randomUUID());
    board.setTitle("Autumn showcase");
    board.setStatus("SHARED");
    when(boardMapper.findByVenueId(venueId, null, 3, 0)).thenReturn(List.of(board));
    when(boardMapper.countByVenueId(venueId, null)).thenReturn(1L);

    final var response = service.listByVenue(venueId, null, 3, 0);

    assertThat(response.totalElements()).isEqualTo(1L);
    assertThat(response.items()).hasSize(1);
    assertThat(response.items().getFirst().id()).isEqualTo(board.getId());
    verify(boardMapper).findByVenueId(venueId, null, 3, 0);
    verify(boardMapper).countByVenueId(venueId, null);
  }
}
