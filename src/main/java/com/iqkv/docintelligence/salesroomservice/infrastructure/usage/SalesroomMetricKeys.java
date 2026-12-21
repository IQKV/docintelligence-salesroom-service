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
