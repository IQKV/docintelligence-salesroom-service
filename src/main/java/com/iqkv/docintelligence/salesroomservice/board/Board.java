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

import java.time.Instant;
import java.util.UUID;

/**
 * Row model for {@code salesroom_boards}.
 */
public class Board {

  private UUID id;
  private String slug;
  private String shareToken;
  private String title;
  private String status;
  private String eventContext;
  private String branding;
  private String formFields;
  private UUID selectedVenueId;
  private UUID createdBy;
  private Instant sharedAt;
  private Instant approvedAt;
  private Instant createdAt;
  private Instant updatedAt;

  public UUID getId() {
    return id;
  }

  public void setId(final UUID id) {
    this.id = id;
  }

  public String getSlug() {
    return slug;
  }

  public void setSlug(final String slug) {
    this.slug = slug;
  }

  public String getShareToken() {
    return shareToken;
  }

  public void setShareToken(final String shareToken) {
    this.shareToken = shareToken;
  }

  public String getTitle() {
    return title;
  }

  public void setTitle(final String title) {
    this.title = title;
  }

  public String getStatus() {
    return status;
  }

  public void setStatus(final String status) {
    this.status = status;
  }

  public String getEventContext() {
    return eventContext;
  }

  public void setEventContext(final String eventContext) {
    this.eventContext = eventContext;
  }

  public String getBranding() {
    return branding;
  }

  public void setBranding(final String branding) {
    this.branding = branding;
  }

  public String getFormFields() {
    return formFields;
  }

  public void setFormFields(final String formFields) {
    this.formFields = formFields;
  }

  public UUID getSelectedVenueId() {
    return selectedVenueId;
  }

  public void setSelectedVenueId(final UUID selectedVenueId) {
    this.selectedVenueId = selectedVenueId;
  }

  public UUID getCreatedBy() {
    return createdBy;
  }

  public void setCreatedBy(final UUID createdBy) {
    this.createdBy = createdBy;
  }

  public Instant getSharedAt() {
    return sharedAt;
  }

  public void setSharedAt(final Instant sharedAt) {
    this.sharedAt = sharedAt;
  }

  public Instant getApprovedAt() {
    return approvedAt;
  }

  public void setApprovedAt(final Instant approvedAt) {
    this.approvedAt = approvedAt;
  }

  public Instant getCreatedAt() {
    return createdAt;
  }

  public void setCreatedAt(final Instant createdAt) {
    this.createdAt = createdAt;
  }

  public Instant getUpdatedAt() {
    return updatedAt;
  }

  public void setUpdatedAt(final Instant updatedAt) {
    this.updatedAt = updatedAt;
  }
}
