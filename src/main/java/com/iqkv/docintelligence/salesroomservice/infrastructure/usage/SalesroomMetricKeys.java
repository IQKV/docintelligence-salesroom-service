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

/**
 * Metric keys this service meters, as registered in the billing metering catalog
 * ({@code iqkv.usage.metrics}).
 *
 * <p>Held locally so adding a metric does not require a usage-SPI change; the values must match the
 * {@code namespace.key} strings declared in billing's configuration.
 */
public final class SalesroomMetricKeys {

  /**
   * Number of boards owned by a tenant ({@code salesroom.boards}).
   */
  public static final String SALESROOM_BOARDS = "salesroom.boards";

  private SalesroomMetricKeys() {
    // Utility class
  }
}
