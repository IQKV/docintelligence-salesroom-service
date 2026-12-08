## 📜 API Documentation

Base path: `/api/v1/salesroom`

All endpoints require a valid RS256 JWT issued by the IAM service unless marked as public.
The JWT must be passed as a `Bearer` token in the `Authorization` header.

---

### Ping (Reachability Probes)

| Method | Path           | Auth                 | Description                                                           |
| ------ | -------------- | -------------------- | --------------------------------------------------------------------- |
| `GET`  | `/ping`        | public               | Unauthenticated reachability probe — no JWT or tenant header required |
| `GET`  | `/tenant/ping` | JWT + `X-Tenant-ID`  | Tenant-scoped probe — echoes resolved tenant key                      |
| `GET`  | `/admin/ping`  | JWT `PLATFORM_ADMIN` | Admin probe — echoes caller's `user_id` claim                         |

`GET /ping` is suitable for infrastructure health checks and smoke tests that run before auth is available.

`GET /tenant/ping` verifies that tenant resolution (from `X-Tenant-ID` header or JWT `tenant_id` claim) is working correctly.

`GET /admin/ping` confirms the caller's JWT is decoded correctly and carries the `PLATFORM_ADMIN` authority.

---

### Tenant & Authority Context

Two conventions apply to every non-public path:

**Tenant context.** The tenant key is resolved before the request is handled, from the `X-Tenant-ID` header (priority 1) or the JWT `tenant_id` claim (priority 2). When neither yields a value, the request is rejected with `400` and an RFC 7807 body — it never reaches a handler. Paths under `/admin/` are exempt: platform administrators operate across tenants, so each admin handler scopes its own request.

**Authorities.** The JWT `authorities` claim drives access control. Tenant callers carry `MEMBER`, `TENANT_OWNER` or `ADMIN`; platform administrators carry `PLATFORM_ADMIN`, which every `/admin/**` path requires. A caller without the required authority receives `403`.

---

### Authorization Model (domain surfaces)

Every domain endpoint follows the same ownership rules:

- **Reads** — any tenant member (`MEMBER`, `TENANT_OWNER`, `ADMIN`) may read any board in the tenant.
- **Mutations** — only the board's creator may mutate it, unless the caller holds `TENANT_OWNER` or `ADMIN` (the owner/admin override). The actor is always derived from the JWT `user_id` claim, never from the request body. Denials return `403`.
- **Deletes** — `DELETE` endpoints carry `@PreAuthorize("hasAnyAuthority('TENANT_OWNER', 'ADMIN')")` at the Spring Security level. A plain `MEMBER` is blocked before the handler is reached regardless of board ownership. The service layer still checks the creator identity for the owner/admin override path.
- **Board scoping** — nested resources (venues, participants, plan items, form answers, comments, selections) resolve strictly within the `{boardId}` of the path. An id that belongs to another board returns `404`, never data.
- **Lifecycle guard** — boards in status `APPROVED` or `ARCHIVED` reject mutations with `400`. An approved board is frozen so its approval snapshot stays truthful.

> Auth legend for the tables below: `member` = any tenant authority; `creator / override` = board creator or `TENANT_OWNER` / `ADMIN`; `owner / admin` = `TENANT_OWNER` or `ADMIN` only (Spring Security enforced); `author / override` = the comment's author or `TENANT_OWNER` / `ADMIN`.

---

### Boards

| Method   | Path                                              | Auth               | Description                                                                                                                                    |
| -------- | ------------------------------------------------- | ------------------ | ---------------------------------------------------------------------------------------------------------------------------------------------- |
| `GET`    | `/boards`                                         | member             | List the calling planner's boards; `venueId` lists every tenant board featuring that venue; `status` filter, `limit`/`offset` paging (max 100) |
| `GET`    | `/boards/count`                                   | member             | Count all boards in the tenant; optional `status` filter                                                                                       |
| `GET`    | `/boards/{id}`                                    | member             | Get a board by id                                                                                                                              |
| `POST`   | `/boards`                                         | member             | Create a board (title required; event context, branding, form fields as jsonb strings)                                                         |
| `PATCH`  | `/boards/{id}`                                    | creator / override | Partially update a board; frozen boards reject `400`                                                                                           |
| `DELETE` | `/boards/{id}`                                    | owner / admin      | Delete a board and its venues                                                                                                                  |
| `GET`    | `/boards/{boardId}/venues`                        | member             | List venues on a board, ordered by position                                                                                                    |
| `GET`    | `/boards/{boardId}/venues/count`                  | member             | Count venues on a board                                                                                                                        |
| `POST`   | `/boards/{boardId}/venues`                        | creator / override | Add a catalog venue to a board (venue id, options, media, annotation, position)                                                                |
| `PATCH`  | `/boards/{boardId}/venues/{boardVenueId}`         | creator / override | Update annotation, options, media, order                                                                                                       |
| `DELETE` | `/boards/{boardId}/venues/{boardVenueId}`         | creator / override | Remove a venue from a board                                                                                                                    |
| `GET`    | `/boards/{boardId}/catalog`                       | member             | Live catalog projection of every venue on a board, ordered by position (1:N)                                                                   |
| `GET`    | `/boards/{boardId}/venues/{boardVenueId}/catalog` | member             | Live catalog projection of one board venue onto its catalog records (1:1)                                                                      |

Board statuses: `DRAFT` → `SHARED` → `APPROVED` → `ARCHIVED`. The share-token surface (generating and revoking client links) belongs to the pitch board microsite, built after the tenant builder.

#### Catalog projections

Read-only, computed live from the catalog tables (the salesroom service shares the catalog database) — nothing is snapshotted. A board venue (`venue_id`) projects one-to-one onto its tenant `venues` row; a board projects one-to-many onto every venue it references, in board order. Each projection optionally carries the venue's children and its master reference, selected with the `include` query parameter (comma-separated): `assets`, `notes`, `text`, `master`. Omitted, blank or unknown values load every section. Curation-only fields (venue `confidence`, `source`, raw `metadata`) and embeddings are never exposed to tenants.

### Participants

| Method   | Path                                   | Auth               | Description                                       |
| -------- | -------------------------------------- | ------------------ | ------------------------------------------------- |
| `GET`    | `/boards/{boardId}/participants`       | member             | List participants on a board                      |
| `GET`    | `/boards/{boardId}/participants/count` | member             | Count participants on a board                     |
| `GET`    | `/boards/{boardId}/participants/{id}`  | member             | Get a participant                                 |
| `POST`   | `/boards/{boardId}/participants`       | creator / override | Add a participant (name, email, role, email gate) |
| `PATCH`  | `/boards/{boardId}/participants/{id}`  | creator / override | Update name, role, email gate                     |
| `DELETE` | `/boards/{boardId}/participants/{id}`  | owner / admin      | Remove a participant                              |

Roles: `CLIENT_CONTACT`, `DECISION_MAKER`, `BUDGET_OWNER`, `OTHER`. When `emailGate` is set, the microsite prompts for identity before access is granted, so the planner learns exactly who opened the board.

### Plan of record

| Method   | Path                           | Auth               | Description                                                |
| -------- | ------------------------------ | ------------------ | ---------------------------------------------------------- |
| `GET`    | `/boards/{boardId}/plan`       | member             | List plan items, ordered by position                       |
| `GET`    | `/boards/{boardId}/plan/count` | member             | Count plan items on a board                                |
| `GET`    | `/boards/{boardId}/plan/{id}`  | member             | Get a plan item                                            |
| `POST`   | `/boards/{boardId}/plan`       | creator / override | Create a plan item (title, owner side, due date, position) |
| `PATCH`  | `/boards/{boardId}/plan/{id}`  | creator / override | Update title, owner side, due date, done flag, order       |
| `DELETE` | `/boards/{boardId}/plan/{id}`  | creator / override | Delete a plan item                                         |

Owner side: `PLANNER` or `CLIENT` — which side owns the next step toward the event.

### Form answers

| Method   | Path                           | Auth               | Description                                                                                                                                                     |
| -------- | ------------------------------ | ------------------ | --------------------------------------------------------------------------------------------------------------------------------------------------------------- |
| `GET`    | `/boards/{boardId}/form`       | member             | List form answers for a board                                                                                                                                   |
| `GET`    | `/boards/{boardId}/form/count` | member             | Count form answers for a board                                                                                                                                  |
| `POST`   | `/boards/{boardId}/form`       | creator / override | Submit an answer — upserts on `(board, fieldKey)`; `answeredBy` is always the calling planner; optional `participantId` must belong to the board; returns `200` |
| `DELETE` | `/boards/{boardId}/form/{id}`  | owner / admin      | Delete a form answer                                                                                                                                            |

Field definitions live as a jsonb array on the board (`form_fields`); each answer references a field key from that definition.

### Comments

| Method   | Path                                   | Auth               | Description                                                                                                     |
| -------- | -------------------------------------- | ------------------ | --------------------------------------------------------------------------------------------------------------- |
| `GET`    | `/boards/{boardId}/comments`           | member             | List comments; optional `boardVenueId` filter; internal comments only with `includeInternal=true` + owner/admin |
| `GET`    | `/boards/{boardId}/comments/count`     | member             | Count comments with the same `boardVenueId` and `includeInternal` logic as list                                 |
| `POST`   | `/boards/{boardId}/comments`           | creator / override | Post a comment (optional `boardVenueId` scope, `internal` flag)                                                 |
| `PATCH`  | `/boards/{boardId}/comments/{id}/body` | author / override  | Update the body of a comment                                                                                    |
| `DELETE` | `/boards/{boardId}/comments/{id}`      | owner / admin      | Delete a comment                                                                                                |

The author is recorded from the JWT — the author side is always `PLANNER` on this surface and never comes from the request body. Client-side comments arrive via the public share-token microsite. Internal comments (`internal=true`) are planner-only notes hidden from the client view.

### Selections

| Method | Path                                 | Auth               | Description                                                                                                                                            |
| ------ | ------------------------------------ | ------------------ | ------------------------------------------------------------------------------------------------------------------------------------------------------ |
| `GET`  | `/boards/{boardId}/selections`       | member             | List all selections for a board                                                                                                                        |
| `GET`  | `/boards/{boardId}/selections/count` | member             | Count selections on a board                                                                                                                            |
| `POST` | `/boards/{boardId}/selections`       | creator / override | Upsert a selection — `FAVOURITE`, `MAYBE`, `REJECTED` or `CHOSEN`; both the `boardVenueId` and `participantId` must belong to the board; returns `200` |

### Activity

| Method | Path                               | Auth   | Description                                                                 |
| ------ | ---------------------------------- | ------ | --------------------------------------------------------------------------- |
| `GET`  | `/boards/{boardId}/activity`       | member | List activity events; `eventType` filter, `limit`/`offset` paging (max 200) |
| `GET`  | `/boards/{boardId}/activity/count` | member | Count activity events; optional `eventType` filter                          |

Event types include `BOARD_OPENED`, `VENUE_VIEWED`, `COMMENT_POSTED`, `SELECTION_CHANGED`, `FORM_ANSWERED`, `APPROVED`, `PLAN_ITEM_DONE`, `BOARD_SHARED`. The feed is append-only.

### Approval

| Method | Path                         | Auth               | Description                                                           |
| ------ | ---------------------------- | ------------------ | --------------------------------------------------------------------- |
| `GET`  | `/boards/{boardId}/approval` | member             | Get the immutable approval record (`404` until approved)              |
| `POST` | `/boards/{boardId}/approval` | creator / override | Approve a board — supplies only `participantId` and `approvedVenueId` |

On approval the service:

1. validates the participant and the venue belong to the board,
2. assembles the snapshot from live board, venue and participant rows (planner annotations excluded — they are internal),
3. computes the SHA-256 content hash over that snapshot,
4. writes the one approval row, flips the board status to `APPROVED`, stamps `approved_at` and sets `selected_venue_id`.

Nothing content-bearing is accepted from the request, so the immutable record cannot be forged. A second approval attempt returns `400`.

---

### Platform Admin Surface

Platform administrators (`PLATFORM_ADMIN`) get a full CRUD mirror of every tenant surface for cross-tenant oversight. Each request is scoped to the tenant named in the `{tenantKey}` path variable — the controller sets the tenant context from it, so the query runs against that tenant's `t_{tenantKey}` schema. The path is under `/admin/`, so it needs no `X-Tenant-ID` header. Unlike the tenant surface, mutations bypass the board creator-ownership check, and comment reads always include internal comments.

#### Boards (Admin Surface)

| Method   | Path                                                           | Auth                 | Description                                                                  |
| -------- | -------------------------------------------------------------- | -------------------- | ---------------------------------------------------------------------------- |
| `GET`    | `/admin/{tenantKey}/boards`                                    | JWT `PLATFORM_ADMIN` | List every board in the tenant; `status` filter, `limit`/`offset` paging     |
| `GET`    | `/admin/{tenantKey}/boards/count`                              | JWT `PLATFORM_ADMIN` | Count every board in the tenant; optional `status` filter                    |
| `GET`    | `/admin/{tenantKey}/boards/{id}`                               | JWT `PLATFORM_ADMIN` | Get a board by id; `404` when it does not exist                              |
| `POST`   | `/admin/{tenantKey}/boards`                                    | JWT `PLATFORM_ADMIN` | Create a board; `created_by` is the calling admin; returns `201`             |
| `PATCH`  | `/admin/{tenantKey}/boards/{id}`                               | JWT `PLATFORM_ADMIN` | Partially update a board; frozen boards reject `400`                         |
| `DELETE` | `/admin/{tenantKey}/boards/{id}`                               | JWT `PLATFORM_ADMIN` | Delete a board and its venues; returns `204`                                 |
| `GET`    | `/admin/{tenantKey}/boards/{id}/venues`                        | JWT `PLATFORM_ADMIN` | List venues on a board, ordered by position                                  |
| `GET`    | `/admin/{tenantKey}/boards/{id}/venues/count`                  | JWT `PLATFORM_ADMIN` | Count venues on a board                                                      |
| `GET`    | `/admin/{tenantKey}/boards/{id}/venues/{boardVenueId}`         | JWT `PLATFORM_ADMIN` | Get a board venue                                                            |
| `POST`   | `/admin/{tenantKey}/boards/{id}/venues`                        | JWT `PLATFORM_ADMIN` | Add a catalog venue to a board; returns `201`                                |
| `PATCH`  | `/admin/{tenantKey}/boards/{id}/venues/{boardVenueId}`         | JWT `PLATFORM_ADMIN` | Update annotation, options, media, order                                     |
| `DELETE` | `/admin/{tenantKey}/boards/{id}/venues/{boardVenueId}`         | JWT `PLATFORM_ADMIN` | Remove a venue from a board; returns `204`                                   |
| `GET`    | `/admin/{tenantKey}/boards/{id}/catalog`                       | JWT `PLATFORM_ADMIN` | Live catalog projection of every venue on a board, ordered by position (1:N) |
| `GET`    | `/admin/{tenantKey}/boards/{id}/venues/{boardVenueId}/catalog` | JWT `PLATFORM_ADMIN` | Live catalog projection of one board venue onto its catalog records (1:1)    |

#### Participants (Admin Surface)

| Method   | Path                                                     | Auth                 | Description                         |
| -------- | -------------------------------------------------------- | -------------------- | ----------------------------------- |
| `GET`    | `/admin/{tenantKey}/boards/{boardId}/participants`       | JWT `PLATFORM_ADMIN` | List participants on a board        |
| `GET`    | `/admin/{tenantKey}/boards/{boardId}/participants/count` | JWT `PLATFORM_ADMIN` | Count participants on a board       |
| `GET`    | `/admin/{tenantKey}/boards/{boardId}/participants/{id}`  | JWT `PLATFORM_ADMIN` | Get a participant                   |
| `POST`   | `/admin/{tenantKey}/boards/{boardId}/participants`       | JWT `PLATFORM_ADMIN` | Add a participant; returns `201`    |
| `PATCH`  | `/admin/{tenantKey}/boards/{boardId}/participants/{id}`  | JWT `PLATFORM_ADMIN` | Update name, role, email gate       |
| `DELETE` | `/admin/{tenantKey}/boards/{boardId}/participants/{id}`  | JWT `PLATFORM_ADMIN` | Remove a participant; returns `204` |

#### Plan of record (Admin Surface)

| Method   | Path                                             | Auth                 | Description                                     |
| -------- | ------------------------------------------------ | -------------------- | ----------------------------------------------- |
| `GET`    | `/admin/{tenantKey}/boards/{boardId}/plan`       | JWT `PLATFORM_ADMIN` | List plan items, ordered by position            |
| `GET`    | `/admin/{tenantKey}/boards/{boardId}/plan/count` | JWT `PLATFORM_ADMIN` | Count plan items on a board                     |
| `GET`    | `/admin/{tenantKey}/boards/{boardId}/plan/{id}`  | JWT `PLATFORM_ADMIN` | Get a plan item                                 |
| `POST`   | `/admin/{tenantKey}/boards/{boardId}/plan`       | JWT `PLATFORM_ADMIN` | Create a plan item; returns `201`               |
| `PATCH`  | `/admin/{tenantKey}/boards/{boardId}/plan/{id}`  | JWT `PLATFORM_ADMIN` | Update title, owner side, due date, done, order |
| `DELETE` | `/admin/{tenantKey}/boards/{boardId}/plan/{id}`  | JWT `PLATFORM_ADMIN` | Delete a plan item; returns `204`               |

#### Form answers (Admin Surface)

| Method   | Path                                             | Auth                 | Description                                                      |
| -------- | ------------------------------------------------ | -------------------- | ---------------------------------------------------------------- |
| `GET`    | `/admin/{tenantKey}/boards/{boardId}/form`       | JWT `PLATFORM_ADMIN` | List form answers for a board                                    |
| `GET`    | `/admin/{tenantKey}/boards/{boardId}/form/count` | JWT `PLATFORM_ADMIN` | Count form answers for a board                                   |
| `POST`   | `/admin/{tenantKey}/boards/{boardId}/form`       | JWT `PLATFORM_ADMIN` | Submit an answer — upserts on `(board, fieldKey)`; returns `200` |
| `DELETE` | `/admin/{tenantKey}/boards/{boardId}/form/{id}`  | JWT `PLATFORM_ADMIN` | Delete a form answer; returns `204`                              |

#### Comments (Admin Surface)

| Method   | Path                                                     | Auth                 | Description                                                                      |
| -------- | -------------------------------------------------------- | -------------------- | -------------------------------------------------------------------------------- |
| `GET`    | `/admin/{tenantKey}/boards/{boardId}/comments`           | JWT `PLATFORM_ADMIN` | List comments; optional `boardVenueId` filter; internal comments always included |
| `GET`    | `/admin/{tenantKey}/boards/{boardId}/comments/count`     | JWT `PLATFORM_ADMIN` | Count comments with the same scope; internal always included                     |
| `POST`   | `/admin/{tenantKey}/boards/{boardId}/comments`           | JWT `PLATFORM_ADMIN` | Post a comment; the author is recorded from the admin's JWT; returns `201`       |
| `PATCH`  | `/admin/{tenantKey}/boards/{boardId}/comments/{id}/body` | JWT `PLATFORM_ADMIN` | Update the body of a comment                                                     |
| `DELETE` | `/admin/{tenantKey}/boards/{boardId}/comments/{id}`      | JWT `PLATFORM_ADMIN` | Delete a comment; returns `204`                                                  |

#### Selections (Admin Surface)

| Method | Path                                                   | Auth                 | Description                                                                                                         |
| ------ | ------------------------------------------------------ | -------------------- | ------------------------------------------------------------------------------------------------------------------- |
| `GET`  | `/admin/{tenantKey}/boards/{boardId}/selections`       | JWT `PLATFORM_ADMIN` | List all selections for a board                                                                                     |
| `GET`  | `/admin/{tenantKey}/boards/{boardId}/selections/count` | JWT `PLATFORM_ADMIN` | Count selections on a board                                                                                         |
| `POST` | `/admin/{tenantKey}/boards/{boardId}/selections`       | JWT `PLATFORM_ADMIN` | Upsert a selection — `FAVOURITE`, `MAYBE`, `REJECTED` or `CHOSEN`; both ids must belong to the board; returns `200` |

#### Activity (Admin Surface)

| Method | Path                                                 | Auth                 | Description                                                       |
| ------ | ---------------------------------------------------- | -------------------- | ----------------------------------------------------------------- |
| `GET`  | `/admin/{tenantKey}/boards/{boardId}/activity`       | JWT `PLATFORM_ADMIN` | List activity events; `eventType` filter, `limit`/`offset` paging |
| `GET`  | `/admin/{tenantKey}/boards/{boardId}/activity/count` | JWT `PLATFORM_ADMIN` | Count activity events; optional `eventType` filter                |

#### Approval (Admin Surface)

| Method | Path                                           | Auth                 | Description                                                                             |
| ------ | ---------------------------------------------- | -------------------- | --------------------------------------------------------------------------------------- |
| `GET`  | `/admin/{tenantKey}/boards/{boardId}/approval` | JWT `PLATFORM_ADMIN` | Get the immutable approval record (`404` until approved)                                |
| `POST` | `/admin/{tenantKey}/boards/{boardId}/approval` | JWT `PLATFORM_ADMIN` | Approve a board on behalf of the tenant; returns `201`; a second approval returns `400` |

---

### Still to come

- **Share links** — client-scoped links that open on any device with no account
- **Public pitch board microsite** — the client-facing short-link page (comments, selections, form answers and approval from the client side)
- **Notifications** — email alerts and digest carrying opens, comments and decisions to the planner

---

### Error Responses

All errors follow RFC 7807 `ProblemDetail` format:

```json
{
    "type": "about:blank",
    "title": "Validation Failed",
    "status": 400,
    "detail": "Request validation failed",
    "instance": "/api/v1/salesroom/ping",
    "correlationId": "abc12345",
    "requestId": "req-a1b2c3d4"
}
```

| Status | When                                                                                                                                                            |
| ------ | --------------------------------------------------------------------------------------------------------------------------------------------------------------- |
| 400    | Validation failure, unresolvable tenant ID, frozen board, invalid selection state, duplicate approval, or a participant/venue that does not belong to the board |
| 401    | Missing or invalid JWT                                                                                                                                          |
| 403    | Insufficient authority — not the board creator (or comment author), or no `PLATFORM_ADMIN` on admin endpoints                                                   |
| 404    | Referenced resource not found, or a nested id that belongs to a different board                                                                                 |
| 500    | Unexpected internal error                                                                                                                                       |

---

### Interactive Documentation

Swagger UI is available at `http://localhost:8089/swagger-ui.html` when running locally.
The Gateway aggregates the Digital Sales Room spec at `/api/v1/salesroom/api-docs`.

> Auth legend: `public` = no token required; `JWT` = valid Bearer token; `JWT + X-Tenant-ID` = valid Bearer token plus a resolvable tenant; `JWT PLATFORM_ADMIN` = JWT with platform administrator authority; `owner / admin` = `TENANT_OWNER` or `ADMIN` enforced at the Spring Security level.
