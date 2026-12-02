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

| Method   | Path                                      | Auth               | Description                                                                            |
| -------- | ----------------------------------------- | ------------------ | -------------------------------------------------------------------------------------- |
| `GET`    | `/boards`                                 | member             | List the calling planner's boards; `status` filter, `limit`/`offset` paging (max 100)  |
| `GET`    | `/boards/count`                           | member             | Count all boards in the tenant; optional `status` filter                               |
| `GET`    | `/boards/{id}`                            | member             | Get a board by id                                                                      |
| `POST`   | `/boards`                                 | member             | Create a board (title required; event context, branding, form fields as jsonb strings) |
| `PATCH`  | `/boards/{id}`                            | creator / override | Partially update a board; frozen boards reject `400`                                   |
| `DELETE` | `/boards/{id}`                            | owner / admin      | Delete a board and its venues                                                          |
| `GET`    | `/boards/{boardId}/venues`                | member             | List venues on a board, ordered by position                                            |
| `GET`    | `/boards/{boardId}/venues/count`          | member             | Count venues on a board                                                                |
| `POST`   | `/boards/{boardId}/venues`                | creator / override | Add a catalog venue to a board (venue id, options, media, annotation, position)        |
| `PATCH`  | `/boards/{boardId}/venues/{boardVenueId}` | creator / override | Update annotation, options, media, order                                               |
| `DELETE` | `/boards/{boardId}/venues/{boardVenueId}` | creator / override | Remove a venue from a board                                                            |

Board statuses: `DRAFT` → `SHARED` → `APPROVED` → `ARCHIVED`. The share-token surface (generating and revoking client links) belongs to the pitch board microsite, built after the tenant builder.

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
