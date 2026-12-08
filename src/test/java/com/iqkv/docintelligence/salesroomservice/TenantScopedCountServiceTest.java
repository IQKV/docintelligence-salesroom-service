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

package com.iqkv.docintelligence.salesroomservice;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.lenient;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.util.Optional;
import java.util.UUID;

import com.iqkv.docintelligence.salesroomservice.activity.ActivityMapper;
import com.iqkv.docintelligence.salesroomservice.activity.ActivityServiceImpl;
import com.iqkv.docintelligence.salesroomservice.board.Board;
import com.iqkv.docintelligence.salesroomservice.board.BoardMapper;
import com.iqkv.docintelligence.salesroomservice.board.BoardNotFoundException;
import com.iqkv.docintelligence.salesroomservice.board.BoardServiceImpl;
import com.iqkv.docintelligence.salesroomservice.board.BoardVenue;
import com.iqkv.docintelligence.salesroomservice.board.BoardVenueMapper;
import com.iqkv.docintelligence.salesroomservice.comment.CommentMapper;
import com.iqkv.docintelligence.salesroomservice.comment.CommentServiceImpl;
import com.iqkv.docintelligence.salesroomservice.form.FormAnswerMapper;
import com.iqkv.docintelligence.salesroomservice.form.FormServiceImpl;
import com.iqkv.docintelligence.salesroomservice.participant.ParticipantMapper;
import com.iqkv.docintelligence.salesroomservice.participant.ParticipantServiceImpl;
import com.iqkv.docintelligence.salesroomservice.plan.PlanItemMapper;
import com.iqkv.docintelligence.salesroomservice.plan.PlanServiceImpl;
import com.iqkv.docintelligence.salesroomservice.selection.SelectionMapper;
import com.iqkv.docintelligence.salesroomservice.selection.SelectionServiceImpl;
import com.iqkv.docintelligence.venue.MasterVenueMapper;
import com.iqkv.docintelligence.venue.VenueAssetMapper;
import com.iqkv.docintelligence.venue.VenueMapper;
import com.iqkv.docintelligence.venue.VenueSmartNoteMapper;
import com.iqkv.docintelligence.venue.VenueTextContentMapper;
import com.iqkv.foundation.entitlement.plan.PlanQuotaGuard;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class TenantScopedCountServiceTest {

  @Mock
  private BoardMapper boardMapper;

  @Mock
  private BoardVenueMapper boardVenueMapper;

  @Mock
  private ParticipantMapper participantMapper;

  @Mock
  private PlanItemMapper planItemMapper;

  @Mock
  private FormAnswerMapper formAnswerMapper;

  @Mock
  private SelectionMapper selectionMapper;

  @Mock
  private CommentMapper commentMapper;

  @Mock
  private ActivityMapper activityMapper;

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

  private UUID boardId;

  @BeforeEach
  void setUp() {
    boardId = UUID.randomUUID();
    final var board = new Board();
    board.setId(boardId);
    board.setCreatedBy(UUID.randomUUID());
    lenient().when(boardMapper.findById(boardId)).thenReturn(Optional.of(board));
  }

  private BoardServiceImpl boardService() {
    return new BoardServiceImpl(boardMapper, boardVenueMapper, venueMapper, venueAssetMapper,
        venueSmartNoteMapper, venueTextContentMapper, masterVenueMapper, planQuotaGuard);
  }

  @Test
  void boardCountIsTenantWideAndCanFilterByStatus() {
    when(boardMapper.countByStatus("APPROVED")).thenReturn(3L);

    final var result = boardService()
        .countByTenant("APPROVED");

    assertThat(result.status()).isEqualTo("APPROVED");
    assertThat(result.total()).isEqualTo(3L);
    verify(boardMapper).countByStatus("APPROVED");
  }

  @Test
  void venueCountValidatesAndScopesToBoard() {
    when(boardVenueMapper.countByBoardId(boardId)).thenReturn(2L);

    final var result = boardService().countVenues(boardId);

    assertThat(result.boardId()).isEqualTo(boardId);
    assertThat(result.total()).isEqualTo(2L);
    verify(boardVenueMapper).countByBoardId(boardId);
  }

  @Test
  void participantCountValidatesAndScopesToBoard() {
    when(participantMapper.countByBoardId(boardId)).thenReturn(4L);

    final var result = new ParticipantServiceImpl(participantMapper, boardMapper)
        .countByBoard(boardId);

    assertThat(result.total()).isEqualTo(4L);
    verify(participantMapper).countByBoardId(boardId);
  }

  @Test
  void planCountValidatesAndScopesToBoard() {
    when(planItemMapper.countByBoardId(boardId)).thenReturn(5L);

    final var result = new PlanServiceImpl(planItemMapper, boardMapper).countByBoard(boardId);

    assertThat(result.total()).isEqualTo(5L);
    verify(planItemMapper).countByBoardId(boardId);
  }

  @Test
  void formAnswerCountValidatesAndScopesToBoard() {
    when(formAnswerMapper.countByBoardId(boardId)).thenReturn(6L);

    final var result = new FormServiceImpl(formAnswerMapper, boardMapper, participantMapper)
        .countByBoard(boardId);

    assertThat(result.total()).isEqualTo(6L);
    verify(formAnswerMapper).countByBoardId(boardId);
  }

  @Test
  void selectionCountValidatesAndScopesToBoard() {
    when(selectionMapper.countByBoardId(boardId)).thenReturn(7L);

    final var result = new SelectionServiceImpl(
        selectionMapper, boardMapper, boardVenueMapper, participantMapper).countByBoard(boardId);

    assertThat(result.total()).isEqualTo(7L);
    verify(selectionMapper).countByBoardId(boardId);
  }

  @Test
  void commentCountsRespectBoardVenueAndInternalVisibilityFilters() {
    final var boardVenueId = UUID.randomUUID();
    when(boardVenueMapper.findByBoardIdAndId(boardId, boardVenueId))
        .thenReturn(Optional.of(new BoardVenue()));
    when(commentMapper.countByBoardVenueId(boardId, boardVenueId, false)).thenReturn(2L);
    when(commentMapper.countByBoardId(boardId, true)).thenReturn(3L);
    final var service = new CommentServiceImpl(commentMapper, boardMapper, boardVenueMapper);

    final var venueResult = service.countByBoard(boardId, boardVenueId, false);
    final var boardResult = service.countByBoard(boardId, null, true);

    assertThat(venueResult.boardVenueId()).isEqualTo(boardVenueId);
    assertThat(venueResult.total()).isEqualTo(2L);
    assertThat(boardResult.total()).isEqualTo(3L);
    verify(commentMapper).countByBoardVenueId(boardId, boardVenueId, false);
    verify(commentMapper).countByBoardId(boardId, true);
  }

  @Test
  void activityCountValidatesBoardAndKeepsEventTypeFilter() {
    when(activityMapper.countByBoardId(boardId, "COMMENT_POSTED")).thenReturn(8L);

    final var result = new ActivityServiceImpl(activityMapper, boardMapper)
        .countByBoard(boardId, "COMMENT_POSTED");

    assertThat(result.eventType()).isEqualTo("COMMENT_POSTED");
    assertThat(result.total()).isEqualTo(8L);
    verify(activityMapper).countByBoardId(boardId, "COMMENT_POSTED");
  }

  @Test
  void missingTenantBoardIsRejectedBeforeNestedCountQuery() {
    when(boardMapper.findById(boardId)).thenReturn(Optional.empty());

    assertThatThrownBy(() -> new PlanServiceImpl(planItemMapper, boardMapper).countByBoard(boardId))
        .isInstanceOf(BoardNotFoundException.class);
  }
}
