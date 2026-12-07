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

import static org.springframework.security.test.web.servlet.setup.SecurityMockMvcConfigurers.springSecurity;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.iqkv.docintelligence.salesroomservice.SalesRoomServiceApplication;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.web.context.WebApplicationContext;

/**
 * Security contract for the platform-admin board endpoints.
 *
 * <p>MockMvc is built from the web application context directly so the full security chain runs
 * in the real order. The path is under {@code /admin/}, so {@code TenantExtractionFilter} does
 * not run and {@code SecurityConfig} enforces the {@code PLATFORM_ADMIN} authority — the
 * {@code {tenantKey}} path variable is handled by the controller, not the tenant filter.
 */
@SpringBootTest(classes = {SalesRoomServiceApplication.class})
@ActiveProfiles("test")
class AdminBoardRestResourceSecurityTest {

  private static final String ADMIN_PATH = "/api/v1/salesroom/admin/ACME1234/boards";
  private static final String ADMIN_BOARD_PATH = ADMIN_PATH + "/00000000-0000-0000-0000-000000000001";
  private static final String ADMIN_BOARD_CATALOG_PATH = ADMIN_BOARD_PATH + "/catalog";
  private static final String ADMIN_BOARD_VENUE_CATALOG_PATH =
      ADMIN_BOARD_PATH + "/venues/00000000-0000-0000-0000-000000000002/catalog";

  @Autowired
  private WebApplicationContext webApplicationContext;

  private MockMvc mockMvc;

  @BeforeEach
  void setUp() {
    mockMvc = MockMvcBuilders.webAppContextSetup(webApplicationContext)
        .apply(springSecurity())
        .build();
  }

  @Test
  @DisplayName("Admin board list rejects an anonymous caller")
  void listRejectsAnonymous() throws Exception {
    mockMvc.perform(get(ADMIN_PATH))
        .andExpect(status().isUnauthorized());
  }

  @Test
  @DisplayName("Admin board list rejects a caller without PLATFORM_ADMIN")
  @WithMockUser(authorities = "MEMBER")
  void listRejectsNonPlatformAdmin() throws Exception {
    mockMvc.perform(get(ADMIN_PATH))
        .andExpect(status().isForbidden());
  }

  @Test
  @DisplayName("Admin board delete rejects a caller without PLATFORM_ADMIN")
  @WithMockUser(authorities = "TENANT_OWNER")
  void deleteRejectsNonPlatformAdmin() throws Exception {
    mockMvc.perform(delete(ADMIN_BOARD_PATH))
        .andExpect(status().isForbidden());
  }

  @Test
  @DisplayName("Admin board catalog projection rejects an anonymous caller")
  void catalogRejectsAnonymous() throws Exception {
    mockMvc.perform(get(ADMIN_BOARD_CATALOG_PATH))
        .andExpect(status().isUnauthorized());
  }

  @Test
  @DisplayName("Admin board catalog projection rejects a caller without PLATFORM_ADMIN")
  @WithMockUser(authorities = "MEMBER")
  void catalogRejectsNonPlatformAdmin() throws Exception {
    mockMvc.perform(get(ADMIN_BOARD_CATALOG_PATH))
        .andExpect(status().isForbidden());
  }

  @Test
  @DisplayName("Admin board venue catalog projection rejects a caller without PLATFORM_ADMIN")
  @WithMockUser(authorities = "TENANT_OWNER")
  void venueCatalogRejectsNonPlatformAdmin() throws Exception {
    mockMvc.perform(get(ADMIN_BOARD_VENUE_CATALOG_PATH))
        .andExpect(status().isForbidden());
  }
}
