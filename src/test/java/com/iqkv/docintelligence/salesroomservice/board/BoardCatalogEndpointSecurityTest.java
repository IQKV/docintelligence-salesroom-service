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

import static org.mockito.Mockito.when;
import static org.springframework.security.test.web.servlet.setup.SecurityMockMvcConfigurers.springSecurity;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.util.List;
import java.util.UUID;
import java.util.stream.Stream;

import com.iqkv.docintelligence.salesroomservice.board.dto.BoardDtos;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.web.context.WebApplicationContext;

/**
 * Security contract for the tenant catalog-projection endpoints.
 */
@SpringBootTest
@ActiveProfiles("test")
class BoardCatalogEndpointSecurityTest {

  private static final String TENANT_ID = "ACME1234";
  private static final UUID BOARD_ID = UUID.fromString("00000000-0000-0000-0000-000000000001");
  private static final UUID BOARD_VENUE_ID = UUID.fromString("00000000-0000-0000-0000-000000000002");

  @Autowired
  private WebApplicationContext webApplicationContext;

  @MockitoBean
  private BoardService boardService;

  private MockMvc mockMvc;

  @BeforeEach
  void setUp() {
    mockMvc = MockMvcBuilders.webAppContextSetup(webApplicationContext)
        .apply(springSecurity())
        .build();
  }

  @ParameterizedTest
  @MethodSource("catalogRoutes")
  @DisplayName("Catalog projection rejects an anonymous caller")
  void rejectsAnonymous(final String path) throws Exception {
    mockMvc.perform(get(path).header("X-Tenant-ID", TENANT_ID))
        .andExpect(status().isUnauthorized());
  }

  @ParameterizedTest
  @MethodSource("catalogRoutes")
  @WithMockUser(authorities = "UNRELATED")
  @DisplayName("Catalog projection rejects a caller without a tenant authority")
  void rejectsCallersWithoutTenantAuthority(final String path) throws Exception {
    mockMvc.perform(get(path).header("X-Tenant-ID", TENANT_ID))
        .andExpect(status().isForbidden());
  }

  @Test
  @WithMockUser(authorities = "MEMBER")
  @DisplayName("Board catalog projection returns the tenant-scoped projection")
  void boardCatalogReturnsProjection() throws Exception {
    when(boardService.projectBoardCatalog(BOARD_ID, null))
        .thenReturn(new BoardDtos.BoardCatalogProjection(BOARD_ID, List.of()));

    mockMvc.perform(get("/api/v1/salesroom/boards/" + BOARD_ID + "/catalog")
            .header("X-Tenant-ID", TENANT_ID))
        .andExpect(status().isOk())
        .andExpect(jsonPath("$.boardId").value(BOARD_ID.toString()));
  }

  private static Stream<String> catalogRoutes() {
    final String board = "/api/v1/salesroom/boards/" + BOARD_ID;
    return Stream.of(
        board + "/catalog",
        board + "/venues/" + BOARD_VENUE_ID + "/catalog");
  }
}
