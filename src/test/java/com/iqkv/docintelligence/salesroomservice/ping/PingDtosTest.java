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

package com.iqkv.docintelligence.salesroomservice.ping;

import static org.assertj.core.api.Assertions.assertThat;

import java.time.Instant;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

/**
 * Happy-path tests for the {@link PingDtos} response records.
 */
class PingDtosTest {

  @Test
  @DisplayName("PublicPongResponse exposes its components")
  void shouldExposePublicPongResponse() {
    // Arrange
    final var timestamp = Instant.parse("2026-01-01T00:00:00Z");

    // Act
    final var response = new PingDtos.PublicPongResponse("pong", timestamp);

    // Assert
    assertThat(response.message()).isEqualTo("pong");
    assertThat(response.timestamp()).isEqualTo(timestamp);
  }

  @Test
  @DisplayName("TenantPongResponse exposes its components")
  void shouldExposeTenantPongResponse() {
    // Arrange
    final var timestamp = Instant.parse("2026-01-01T00:00:00Z");

    // Act
    final var response = new PingDtos.TenantPongResponse("pong", "acme", timestamp);

    // Assert
    assertThat(response.message()).isEqualTo("pong");
    assertThat(response.tenantKey()).isEqualTo("acme");
    assertThat(response.timestamp()).isEqualTo(timestamp);
  }

  @Test
  @DisplayName("AdminPongResponse exposes its components")
  void shouldExposeAdminPongResponse() {
    // Arrange
    final var timestamp = Instant.parse("2026-01-01T00:00:00Z");

    // Act
    final var response = new PingDtos.AdminPongResponse("pong", "user-1", timestamp);

    // Assert
    assertThat(response.message()).isEqualTo("pong");
    assertThat(response.actorId()).isEqualTo("user-1");
    assertThat(response.timestamp()).isEqualTo(timestamp);
  }
}
