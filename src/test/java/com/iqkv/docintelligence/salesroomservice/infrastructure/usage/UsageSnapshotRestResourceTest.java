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

package com.iqkv.docintelligence.salesroomservice.infrastructure.usage;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

import java.util.List;

import com.iqkv.docintelligence.salesroomservice.board.BoardMapper;
import com.iqkv.foundation.tenancy.TenantContext;
import com.iqkv.foundation.usage.spi.MetricUnit;
import com.iqkv.foundation.usage.spi.SubjectType;
import com.iqkv.foundation.usage.spi.UsageSnapshotRequest;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
@DisplayName("UsageSnapshotRestResource Unit Tests")
class UsageSnapshotRestResourceTest {

  private static final String TENANT_KEY = "testkey";

  @Mock
  private BoardMapper boardMapper;

  private UsageSnapshotRestResource resource;

  @BeforeEach
  void setUp() {
    resource = new UsageSnapshotRestResource(boardMapper);
  }

  @AfterEach
  void tearDown() {
    TenantContext.clear();
  }

  @Test
  @DisplayName("Should report the board count when no metric filter is given")
  void shouldReportBoardsWhenNoFilter() {
    // Arrange
    when(boardMapper.countByStatus(null)).thenReturn(7L);

    // Act
    final var response = resource.snapshot(
        new UsageSnapshotRequest(SubjectType.TENANT, TENANT_KEY, List.of()));

    // Assert
    assertThat(response.snapshots()).hasSize(1);
    final var boards = response.snapshots().get(0);
    assertThat(boards.metric()).isEqualTo(SalesroomMetricKeys.SALESROOM_BOARDS);
    assertThat(boards.unit()).isEqualTo(MetricUnit.COUNT);
    assertThat(boards.value()).isEqualTo(7L);
    // The tenant scoping is confined to the request.
    assertThatThrownBy(TenantContext::getCurrentTenant).isInstanceOf(IllegalStateException.class);
  }

  @Test
  @DisplayName("Should report the board count when the filter names salesroom.boards")
  void shouldReportBoardsWhenRequested() {
    // Arrange
    when(boardMapper.countByStatus(null)).thenReturn(3L);

    // Act
    final var response = resource.snapshot(
        new UsageSnapshotRequest(SubjectType.TENANT, TENANT_KEY,
            List.of(SalesroomMetricKeys.SALESROOM_BOARDS)));

    // Assert
    assertThat(response.snapshots()).hasSize(1);
    assertThat(response.snapshots().get(0).metric()).isEqualTo(SalesroomMetricKeys.SALESROOM_BOARDS);
    assertThat(response.snapshots().get(0).value()).isEqualTo(3L);
    verify(boardMapper).countByStatus(null);
  }

  @Test
  @DisplayName("Should report nothing when the filter names only an unrelated metric")
  void shouldOmitWhenUnrelatedMetricRequested() {
    // Act
    final var response = resource.snapshot(
        new UsageSnapshotRequest(SubjectType.TENANT, TENANT_KEY, List.of("catalog.venues")));

    // Assert
    assertThat(response.snapshots()).isEmpty();
    verifyNoInteractions(boardMapper);
    assertThatThrownBy(TenantContext::getCurrentTenant).isInstanceOf(IllegalStateException.class);
  }

  @Test
  @DisplayName("Should report nothing for a non-tenant subject")
  void shouldReportNothingForUserSubject() {
    // Act
    final var response = resource.snapshot(
        new UsageSnapshotRequest(SubjectType.USER, "user-1", List.of()));

    // Assert
    assertThat(response.snapshots()).isEmpty();
    verifyNoInteractions(boardMapper);
    assertThatThrownBy(TenantContext::getCurrentTenant).isInstanceOf(IllegalStateException.class);
  }
}
