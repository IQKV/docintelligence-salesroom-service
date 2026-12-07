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

import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;
import static org.springframework.security.test.web.servlet.setup.SecurityMockMvcConfigurers.springSecurity;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.util.UUID;
import java.util.stream.Stream;

import com.iqkv.docintelligence.salesroomservice.board.BoardService;
import com.iqkv.docintelligence.salesroomservice.board.dto.BoardDtos;
import org.junit.jupiter.api.BeforeEach;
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

@SpringBootTest
@ActiveProfiles("test")
class TenantCountEndpointSecurityTest {

  private static final String TENANT_ID = "ACME1234";
  private static final UUID BOARD_ID = UUID.fromString("00000000-0000-0000-0000-000000000001");

  @Autowired
  private WebApplicationContext webApplicationContext;

  private MockMvc mockMvc;

  @MockitoBean
  private BoardService boardService;

  @BeforeEach
  void setUp() {
    mockMvc = MockMvcBuilders.webAppContextSetup(webApplicationContext)
        .apply(springSecurity())
        .build();
  }

  @ParameterizedTest
  @MethodSource("countRoutes")
  @WithMockUser(authorities = "UNRELATED")
  void rejectsCallersWithoutTenantReadAuthority(final String path) throws Exception {
    mockMvc.perform(get(path).header("X-Tenant-ID", TENANT_ID))
        .andExpect(status().isForbidden());
  }

  @Test
  @WithMockUser(authorities = "MEMBER")
  void rejectsCountRequestWithoutTenantContext() throws Exception {
    mockMvc.perform(get("/api/v1/salesroom/boards/count"))
        .andExpect(status().isBadRequest());

    verifyNoInteractions(boardService);
  }

  @Test
  @WithMockUser(authorities = "MEMBER")
  void boardCountRouteReturnsTenantScopedCount() throws Exception {
    when(boardService.countByTenant(null)).thenReturn(new BoardDtos.BoardCountResponse(null, 2L));

    mockMvc.perform(get("/api/v1/salesroom/boards/count").header("X-Tenant-ID", TENANT_ID))
        .andExpect(status().isOk())
        .andExpect(jsonPath("$.total").value(2));

    verify(boardService).countByTenant(null);
  }

  private static Stream<String> countRoutes() {
    final String prefix = "/api/v1/salesroom/boards/";
    final String board = prefix + BOARD_ID;
    return Stream.of(
        prefix + "count",
        board + "/venues/count",
        board + "/participants/count",
        board + "/plan/count",
        board + "/form/count",
        board + "/selections/count",
        board + "/comments/count",
        board + "/activity/count");
  }
}
