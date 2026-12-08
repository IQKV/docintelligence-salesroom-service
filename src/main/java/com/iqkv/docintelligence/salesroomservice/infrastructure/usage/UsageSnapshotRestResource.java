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

import java.time.Instant;
import java.util.List;

import com.iqkv.docintelligence.salesroomservice.board.BoardMapper;
import com.iqkv.foundation.tenancy.TenantContext;
import com.iqkv.foundation.usage.spi.MetricUnit;
import com.iqkv.foundation.usage.spi.SubjectType;
import com.iqkv.foundation.usage.spi.UsageSnapshot;
import com.iqkv.foundation.usage.spi.UsageSnapshotProvider;
import com.iqkv.foundation.usage.spi.UsageSnapshotRequest;
import com.iqkv.foundation.usage.spi.UsageSnapshotResponse;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * Salesroom-owned metric source of truth, pulled by billing's reconciliation job.
 *
 * <p>Implements the {@link UsageSnapshotProvider} contract: for a tenant subject it returns the
 * authoritative {@code salesroom.boards} level derived from the tenant's {@code salesroom_boards}
 * table, so gauge drift from missed or mis-applied deltas is corrected. Trusted like an internal
 * endpoint — no authentication is required because it is reachable only on the internal network,
 * mirroring the usage ingest fallback in billing.
 *
 * <p>Tenancy here is schema-per-tenant, so the request's {@code subjectKey} is set as the active
 * tenant for the duration of the query — the MyBatis schema interceptor routes
 * {@code salesroom_boards} to {@code t_{tenantKey}}.
 */
@RestController
@RequestMapping("/api/v1/salesroom")
@Tag(name = "Usage Snapshot Internal", description = "Internal usage snapshot provider — no auth required")
public class UsageSnapshotRestResource implements UsageSnapshotProvider {

  private final BoardMapper boardMapper;

  public UsageSnapshotRestResource(final BoardMapper boardMapper) {
    this.boardMapper = boardMapper;
  }

  @Override
  @PostMapping(UsageSnapshotProvider.PATH)
  @Operation(
      summary = "Report authoritative usage levels",
      description = "Returns the tenant's current board count for salesroom.boards. A metric this "
                    + "service cannot report is omitted; the caller leaves omitted metrics "
                    + "untouched. No authentication required — the endpoint is internal-network only.")
  @ApiResponses({
      @ApiResponse(responseCode = "200", description = "Levels reported")
  })
  public UsageSnapshotResponse snapshot(@RequestBody final UsageSnapshotRequest request) {
    if (request.subjectType() != SubjectType.TENANT) {
      return new UsageSnapshotResponse(List.of());
    }
    final List<String> metrics = request.metrics();
    if (!metrics.isEmpty() && !metrics.contains(SalesroomMetricKeys.SALESROOM_BOARDS)) {
      return new UsageSnapshotResponse(List.of());
    }

    TenantContext.setCurrentTenant(request.subjectKey());
    try {
      return new UsageSnapshotResponse(List.of(
          new UsageSnapshot(SalesroomMetricKeys.SALESROOM_BOARDS, MetricUnit.COUNT,
              boardMapper.countByStatus(null), Instant.now())));
    } finally {
      TenantContext.clear();
    }
  }
}
