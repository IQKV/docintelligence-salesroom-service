> ## What is this template all about?
>
> A production-ready starter kit that comes with the routine checks already in place — CI build, commit-message and pull-request title validation, and automated dependency updates. It lets you start from working functionality rather than wiring the basics from scratch.

---

# Document Intelligence Digital Sales Room

A multi-tenant, JWT-secured microservice on the iQ Key Value platform, backed by PostgreSQL, RabbitMQ, MinIO, and Ollama.

## About

The Digital Sales Room powers the **Digital Sales Room for Events** — the client-facing salesroom your buyers can actually use. Select venues from your library, generate a branded interactive page in one click, and send the link. Your client browses, asks questions, and approves — no PDF, no account, no back-and-forth.

- **Brief to pitch in minutes** — pick venues, click Generate, send a link. Done before the client follows up.
- **No client login required** — the client opens a link on any device, browses photos and floor plans, and approves.
- **Questions in context** — the client comments on a specific venue; you answer right there, not scattered across email threads.
- **Immutable approval record** — on approval, every field, file, and decision is locked with a timestamp. No disputes later.
- **Who it's for** — event agencies pitching venue shortlists to their clients.

### What this service includes

- **Venue library access** — reads venues from the shared catalog database via the `com.iqkv:docintelligence-venue` data layer already on the classpath; boards project those venues read-only (one-to-one and one-to-many, with their children), so pitches are built from live catalog data; this service owns pitches, not the venue library
- **Feature-sliced layout** — one package per vertical feature slice; `ping` ships as the reference slice, all eight domain slices are implemented
- **Three security tiers** — public, tenant JWT (`MEMBER` / `TENANT_OWNER` / `ADMIN`), and platform admin (`PLATFORM_ADMIN`)
- **Board ownership model** — reads are open to any tenant member; every mutation is gated on the board's creator, with a `TENANT_OWNER` / `ADMIN` override; approved boards are frozen
- **Multi-tenant isolation** — tenant context resolved from the `X-Tenant-ID` header or the JWT `tenant_id` claim before every request
- **Persistence** — PostgreSQL via MyBatis (XML mappers); the same database as `docintelligence-catalog-service` in production; Liquibase manages system and per-tenant schema migrations
- **Object storage** — MinIO (S3-compatible) client bound to a private `salesroom-assets` bucket; clients receive presigned URLs
- **Messaging** — RabbitMQ consumer for IAM tenant provisioning events (`tenant.created` / `tenant.updated`)
- **AI connectivity** — Spring AI Ollama starter pre-wired via `spring.ai.ollama.*` (base URL and models configurable per environment)
- **Observability** — Micrometer + Prometheus + structured JSON logging (Logstash encoder)
- **Quality tooling** — Checkstyle, JaCoCo, ArchUnit, Husky git hooks, commitlint

## Quick Links

- [API Documentation](./docs/api/README.md)
- [Architecture Overview](./docs/architecture/README.md)
- [Deployment Guide](./docs/deployment/README.md)
- [Contributing Guidelines](.github/CONTRIBUTING.md)

## API

Base path: `/api/v1/salesroom`. All domain endpoints require a valid JWT and a resolved tenant context.

**Authorization model** (applies to every table below):

- **Reads** — any tenant member (`MEMBER`, `TENANT_OWNER`, `ADMIN`).
- **Mutations** — the board's creator, or any caller holding `TENANT_OWNER` / `ADMIN` (owner/admin override). Denials return 403.
- **Deletes** — `DELETE` endpoints require `TENANT_OWNER` or `ADMIN` at the Spring Security level (plain `MEMBER` is blocked before reaching the handler), plus the service-layer ownership check.
- **Platform admin** — `/admin/**` paths require `PLATFORM_ADMIN`; they bypass the ownership rules above and are documented under [Platform admin surface](#platform-admin-surface) below.
- **Board scoping** — nested resources (venues, participants, plan items, answers, comments, selections) resolve strictly within the `{boardId}` of the path; an id from another board returns 404.
- **Lifecycle guard** — boards in status `APPROVED` or `ARCHIVED` reject mutations with 400; an approved board is frozen so its approval snapshot stays valid.

> Auth legend: `member` = any tenant authority; `creator / override` = board creator or `TENANT_OWNER` / `ADMIN`; `owner / admin` = `TENANT_OWNER` or `ADMIN` only (Spring Security enforced); `author / override` = the comment's author or `TENANT_OWNER` / `ADMIN`.

### Ping

| Method | Path           | Auth                 | Description                                                           |
| :----- | :------------- | :------------------- | :-------------------------------------------------------------------- |
| `GET`  | `/ping`        | public               | Unauthenticated reachability probe — no JWT or tenant header required |
| `GET`  | `/tenant/ping` | JWT + `X-Tenant-ID`  | Tenant-scoped probe — echoes the resolved tenant key                  |
| `GET`  | `/admin/ping`  | JWT `PLATFORM_ADMIN` | Admin probe — echoes the caller's `user_id` claim                     |

### Boards

| Method   | Path                                              | Auth               | Description                                                 |
| :------- | :------------------------------------------------ | :----------------- | :---------------------------------------------------------- |
| `GET`    | `/boards`                                         | member             | List the calling planner's boards (paged, ≤100)             |
| `GET`    | `/boards/count`                                   | member             | Count all boards in the tenant; optional `status` filter    |
| `GET`    | `/boards/{id}`                                    | member             | Get a board by id                                           |
| `POST`   | `/boards`                                         | member             | Create a board                                              |
| `PATCH`  | `/boards/{id}`                                    | creator / override | Partially update a board; frozen boards reject 400          |
| `DELETE` | `/boards/{id}`                                    | owner / admin      | Delete a board and its venues                               |
| `GET`    | `/boards/{boardId}/venues`                        | member             | List venues on a board                                      |
| `GET`    | `/boards/{boardId}/venues/count`                  | member             | Count venues on a board                                     |
| `POST`   | `/boards/{boardId}/venues`                        | creator / override | Add a catalog venue to a board                              |
| `PATCH`  | `/boards/{boardId}/venues/{boardVenueId}`         | creator / override | Update annotation, options, media, order                    |
| `DELETE` | `/boards/{boardId}/venues/{boardVenueId}`         | creator / override | Remove a venue from a board                                 |
| `GET`    | `/boards/{boardId}/catalog`                       | member             | Project every catalog venue on the board (1:N, board order) |
| `GET`    | `/boards/{boardId}/venues/{boardVenueId}/catalog` | member             | Project one board venue onto its catalog records (1:1)      |

Board statuses: `DRAFT` → `SHARED` → `APPROVED` → `ARCHIVED`.

**Catalog projections** — read-only and computed live from the shared catalog tables; nothing is snapshotted. A board venue projects one-to-one onto its tenant `venues` row; a board projects one-to-many onto every venue it references, in board order. Opt in to the venue's children and master reference with `?include=assets,notes,text,master` (comma-separated; omitted, blank or unknown values load every section). Curation-only fields (venue `confidence`, `source`, raw `metadata`) and embeddings are never exposed.

### Participants

| Method   | Path                                   | Auth               | Description                   |
| :------- | :------------------------------------- | :----------------- | :---------------------------- |
| `GET`    | `/boards/{boardId}/participants`       | member             | List participants on a board  |
| `GET`    | `/boards/{boardId}/participants/count` | member             | Count participants on a board |
| `GET`    | `/boards/{boardId}/participants/{id}`  | member             | Get a participant             |
| `POST`   | `/boards/{boardId}/participants`       | creator / override | Add a participant             |
| `PATCH`  | `/boards/{boardId}/participants/{id}`  | creator / override | Update name, role, email gate |
| `DELETE` | `/boards/{boardId}/participants/{id}`  | owner / admin      | Remove a participant          |

Roles: `CLIENT_CONTACT`, `DECISION_MAKER`, `BUDGET_OWNER`, `OTHER`. When `emailGate` is set, the microsite prompts for identity before access is granted.

### Plan of record

| Method   | Path                           | Auth               | Description                           |
| :------- | :----------------------------- | :----------------- | :------------------------------------ |
| `GET`    | `/boards/{boardId}/plan`       | member             | List plan items (ordered by position) |
| `GET`    | `/boards/{boardId}/plan/count` | member             | Count plan items on a board           |
| `GET`    | `/boards/{boardId}/plan/{id}`  | member             | Get a plan item                       |
| `POST`   | `/boards/{boardId}/plan`       | creator / override | Create a plan item                    |
| `PATCH`  | `/boards/{boardId}/plan/{id}`  | creator / override | Update title, done, order             |
| `DELETE` | `/boards/{boardId}/plan/{id}`  | creator / override | Delete a plan item                    |

Owner side: `PLANNER` or `CLIENT` — which side owns the next step toward the event.

### Form answers

| Method   | Path                           | Auth               | Description                                                                                                  |
| :------- | :----------------------------- | :----------------- | :----------------------------------------------------------------------------------------------------------- |
| `GET`    | `/boards/{boardId}/form`       | member             | List form answers for a board                                                                                |
| `GET`    | `/boards/{boardId}/form/count` | member             | Count form answers for a board                                                                               |
| `POST`   | `/boards/{boardId}/form`       | creator / override | Submit an answer — upserts on `(board, fieldKey)`; `answeredBy` is always the calling planner; returns `200` |
| `DELETE` | `/boards/{boardId}/form/{id}`  | owner / admin      | Delete a form answer                                                                                         |

Field definitions live as a jsonb array on the board (`formFields`); each answer references a key from that definition.

### Comments

| Method   | Path                                   | Auth               | Description                                                                                                     |
| :------- | :------------------------------------- | :----------------- | :-------------------------------------------------------------------------------------------------------------- |
| `GET`    | `/boards/{boardId}/comments`           | member             | List comments; optional `boardVenueId` filter; internal comments only with `includeInternal=true` + owner/admin |
| `GET`    | `/boards/{boardId}/comments/count`     | member             | Count comments with the same scope and privilege logic as list                                                  |
| `POST`   | `/boards/{boardId}/comments`           | creator / override | Post a comment — the author is recorded from the JWT, never the body                                            |
| `PATCH`  | `/boards/{boardId}/comments/{id}/body` | author / override  | Update the body — only the comment's author (or owner/admin)                                                    |
| `DELETE` | `/boards/{boardId}/comments/{id}`      | owner / admin      | Delete a comment                                                                                                |

The author side is always `PLANNER` on this surface. Client-side comments arrive later via the public share-token microsite. Internal comments (`internal=true`) are planner-only notes hidden from the client view.

### Selections

| Method | Path                                 | Auth               | Description                                                                                                          |
| :----- | :----------------------------------- | :----------------- | :------------------------------------------------------------------------------------------------------------------- |
| `GET`  | `/boards/{boardId}/selections`       | member             | List all selections for a board                                                                                      |
| `GET`  | `/boards/{boardId}/selections/count` | member             | Count selections on a board                                                                                          |
| `POST` | `/boards/{boardId}/selections`       | creator / override | Upsert a selection — `FAVOURITE`, `MAYBE`, `REJECTED`, or `CHOSEN`; both ids must belong to the board; returns `200` |

### Activity

| Method | Path                               | Auth   | Description                                                                              |
| :----- | :--------------------------------- | :----- | :--------------------------------------------------------------------------------------- |
| `GET`  | `/boards/{boardId}/activity`       | member | List activity events (filterable by `eventType`, `limit`/`offset` paging, ≤200 per page) |
| `GET`  | `/boards/{boardId}/activity/count` | member | Count activity events; optional `eventType` filter                                       |

Event types: `BOARD_OPENED`, `VENUE_VIEWED`, `COMMENT_POSTED`, `SELECTION_CHANGED`, `FORM_ANSWERED`, `APPROVED`, `PLAN_ITEM_DONE`, `BOARD_SHARED`. The feed is append-only.

### Approval

| Method | Path                         | Auth               | Description                                                                                                                                                                                                                                                                                        |
| :----- | :--------------------------- | :----------------- | :------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------- |
| `GET`  | `/boards/{boardId}/approval` | member             | Get the immutable approval record (404 until approved)                                                                                                                                                                                                                                             |
| `POST` | `/boards/{boardId}/approval` | creator / override | Approve a board — the service builds the snapshot from live data, computes the SHA-256 content hash, flips the status to `APPROVED` and stamps the timestamp. The caller supplies only the participant id and the agreed venue id, both validated against the board; a second approval returns 400 |

### Platform admin surface

Platform administrators (`PLATFORM_ADMIN`) get a full CRUD mirror of every tenant surface for cross-tenant oversight. Each request is scoped to the tenant named in the `{tenantKey}` path variable — the controller sets the tenant context from it, so the query runs against that tenant's `t_{tenantKey}` schema; the path is under `/admin/`, so no `X-Tenant-ID` header is required. Unlike the tenant surface, mutations bypass the board creator-ownership check, and comment reads always include internal comments.

| Method   | Path                                                           | Auth                 | Description                                                              |
| :------- | :------------------------------------------------------------- | :------------------- | :----------------------------------------------------------------------- |
| `GET`    | `/admin/{tenantKey}/boards`                                    | JWT `PLATFORM_ADMIN` | List every board in the tenant; `status` filter, `limit`/`offset` paging |
| `GET`    | `/admin/{tenantKey}/boards/count`                              | JWT `PLATFORM_ADMIN` | Count every board in the tenant; optional `status` filter                |
| `GET`    | `/admin/{tenantKey}/boards/{id}`                               | JWT `PLATFORM_ADMIN` | Get a board by id                                                        |
| `POST`   | `/admin/{tenantKey}/boards`                                    | JWT `PLATFORM_ADMIN` | Create a board; `created_by` is the calling admin; returns `201`         |
| `PATCH`  | `/admin/{tenantKey}/boards/{id}`                               | JWT `PLATFORM_ADMIN` | Partially update a board; frozen boards reject `400`                     |
| `DELETE` | `/admin/{tenantKey}/boards/{id}`                               | JWT `PLATFORM_ADMIN` | Delete a board and its venues; returns `204`                             |
| `GET`    | `/admin/{tenantKey}/boards/{id}/venues`                        | JWT `PLATFORM_ADMIN` | List venues on a board                                                   |
| `GET`    | `/admin/{tenantKey}/boards/{id}/venues/count`                  | JWT `PLATFORM_ADMIN` | Count venues on a board                                                  |
| `GET`    | `/admin/{tenantKey}/boards/{id}/venues/{boardVenueId}`         | JWT `PLATFORM_ADMIN` | Get a board venue                                                        |
| `POST`   | `/admin/{tenantKey}/boards/{id}/venues`                        | JWT `PLATFORM_ADMIN` | Add a catalog venue to a board; returns `201`                            |
| `PATCH`  | `/admin/{tenantKey}/boards/{id}/venues/{boardVenueId}`         | JWT `PLATFORM_ADMIN` | Update annotation, options, media, order                                 |
| `DELETE` | `/admin/{tenantKey}/boards/{id}/venues/{boardVenueId}`         | JWT `PLATFORM_ADMIN` | Remove a venue from a board; returns `204`                               |
| `GET`    | `/admin/{tenantKey}/boards/{id}/catalog`                       | JWT `PLATFORM_ADMIN` | Project every catalog venue on a board (1:N, board order)                |
| `GET`    | `/admin/{tenantKey}/boards/{id}/venues/{boardVenueId}/catalog` | JWT `PLATFORM_ADMIN` | Project one board venue onto its catalog records (1:1)                   |

Every nested surface below hangs off `/admin/{tenantKey}/boards/{boardId}` and carries the same `PLATFORM_ADMIN` requirement:

| Resource     | Suffix          | Methods                                                                                         |
| :----------- | :-------------- | :---------------------------------------------------------------------------------------------- |
| Participants | `/participants` | `GET` list · `GET` `/count` · `GET` `/{id}` · `POST` · `PATCH` `/{id}` · `DELETE` `/{id}`       |
| Plan         | `/plan`         | `GET` list · `GET` `/count` · `GET` `/{id}` · `POST` · `PATCH` `/{id}` · `DELETE` `/{id}`       |
| Form answers | `/form`         | `GET` list · `GET` `/count` · `POST` upsert (`200`) · `DELETE` `/{id}`                          |
| Comments     | `/comments`     | `GET` list (incl. internal) · `GET` `/count` · `POST` · `PATCH` `/{id}/body` · `DELETE` `/{id}` |
| Selections   | `/selections`   | `GET` list · `GET` `/count` · `POST` upsert (`200`)                                             |
| Activity     | `/activity`     | `GET` list · `GET` `/count`                                                                     |
| Approval     | `/approval`     | `GET` · `POST` approve (`201`)                                                                  |

## Tenant Schema

The service creates its own tables in the `t_{tenantKey}` schema when IAM emits `tenant.created`. Catalog venues are referenced by id and read read-only — no database foreign key crosses the service boundary.

| Table                    | Purpose                                                                                                                         |
| :----------------------- | :------------------------------------------------------------------------------------------------------------------------------ |
| `salesroom_boards`       | The salesroom itself — slug, share token, title, event context, branding, form field definitions, status, `created_by`          |
| `salesroom_board_venues` | Picked catalog venues — venue id, position, planner annotation, frozen snapshot, options, media                                 |
| `salesroom_participants` | People on the client side — name, email, role, email gate, opened-at timestamp                                                  |
| `salesroom_plan_items`   | Plan of record — next steps with owner side, due date, done flag, position                                                      |
| `salesroom_form_answers` | Answers to the planner's form fields — field key, value, answered-by side (unique per board + field)                            |
| `salesroom_comments`     | Two-sided Q&A and notes — board or venue scope, `author_user_id`, author side, internal flag, body                              |
| `salesroom_selections`   | Per-participant per-venue selection state — FAVOURITE, MAYBE, REJECTED, CHOSEN (unique per participant + venue)                 |
| `salesroom_activity`     | Append-only engagement feed — event type, actor side, jsonb payload                                                             |
| `salesroom_approvals`    | Immutable approval snapshot — service-built frozen jsonb, SHA-256 content hash, approver identity, timestamp (unique per board) |

## Gateway

The service is routed through `foundation-gateway-service`:

- `SALESROOM_SERVICE_URI` (default `http://localhost:8089`) backs the `/api/v1/salesroom/**` and `/api/v1/salesroom/api-docs` routes
- The public paths are `/api/v1/salesroom/api-docs` and `/api/v1/salesroom/ping`; everything else requires a JWT
- The local service port is **8089** (`SERVER_PORT`)

## Tech Stack

- Java 25 / Spring Boot (latest via parent POM)
- Spring AI Ollama starter (local LLM connectivity)
- MyBatis 3.x (no JPA) + PostgreSQL 17
- Liquibase for schema migrations
- RabbitMQ for async messaging
- Spring Security + OAuth2 Resource Server (RS256 JWT)
- MinIO client for S3-compatible object storage
- Micrometer + Prometheus
- springdoc-openapi (Swagger UI)

## Observability

- **Actuator endpoints** — `health` (liveness + readiness probes), `info`, `metrics`, and `prometheus` exposed on the management port (`8081`)
- **Structured logging** — JSON log output via the Logstash encoder; every request carries a correlation ID set by `CorrelationIdFilter`
- **Metrics** — Micrometer/Prometheus registry exposes standard JVM, HTTP, and Spring Boot meters

## Prerequisites

- JDK 25 (Eclipse Temurin)
- Maven 3.9+
- Node.js >= 22.15.0 & pnpm >= 10.33.2 (git hooks)
- Docker & Docker Compose
- [Ollama](https://ollama.com) running locally with at least one model pulled (e.g. `ollama pull llama3.2`)

## Quick Start

```bash
# Clone the repository
git clone https://github.com/IQKV/docintelligence-salesroom-service.git
cd docintelligence-salesroom-service

# Install git hooks
pnpm install

# Pull a model into Ollama (one-time)
ollama pull llama3.2

# Copy environment variables
cp .env.example .env.local
# Defaults point to Ollama on localhost:11434 — no edits needed for first-run

# Start infrastructure dependencies (PostgreSQL, RabbitMQ, MinIO)
docker compose up -d

# Run the service
./mvnw spring-boot:run -Pdev
# → API:          http://localhost:8089
# → Actuator:     http://localhost:8081/actuator/health
# → Swagger:      http://localhost:8089/swagger-ui.html
# → MinIO:        http://localhost:9003 (console)
# → Via gateway:  http://localhost:8080/api/v1/salesroom/ping
```

## Environment Variables

| Variable                              | Default                  | Description                                               |
| :------------------------------------ | :----------------------- | :-------------------------------------------------------- |
| `SERVER_PORT`                         | `8089`                   | Service port (gateway expects 8089 locally)               |
| `DB_HOST`                             | `localhost`              | PostgreSQL host                                           |
| `DB_PORT`                             | `5432`                   | PostgreSQL port                                           |
| `DB_NAME`                             | `salesroomservice`       | Database name (the shared catalog database in production) |
| `DB_USERNAME`                         | `svc_salesroom_dba`      | Database user                                             |
| `DB_PASSWORD`                         | `svc_salesroom_dba`      | Database password                                         |
| `RABBITMQ_HOST`                       | `localhost`              | RabbitMQ host                                             |
| `RABBITMQ_PORT`                       | `5672`                   | RabbitMQ AMQP port                                        |
| `RABBITMQ_USERNAME`                   | `svc_salesroom_rmq`      | RabbitMQ user                                             |
| `RABBITMQ_PASSWORD`                   | `svc_salesroom_rmq`      | RabbitMQ password                                         |
| `OBJECTSTORAGE_ENDPOINT`              | `http://localhost:9000`  | S3-compatible endpoint (MinIO in SIT/UAT)                 |
| `OBJECTSTORAGE_PUBLIC_ENDPOINT`       | _(empty)_                | Public URL used to rewrite presigned URLs                 |
| `OBJECTSTORAGE_ACCESS_KEY`            | `iqkv`                   | S3 access key                                             |
| `OBJECTSTORAGE_SECRET_KEY`            | `iqkv_password`          | S3 secret key                                             |
| `OBJECTSTORAGE_BUCKET_NAME`           | `salesroom-assets`       | Private bucket holding salesroom assets                   |
| `OBJECTSTORAGE_REGION`                | `us-east-1`              | S3 region                                                 |
| `OBJECTSTORAGE_SSL`                   | `false`                  | Use HTTPS for the S3 endpoint                             |
| `SPRING_PROFILES_ACTIVE`              | `local`                  | Active Spring profile                                     |
| `MESSAGING_ENABLED`                   | `false`                  | Maps to `iqkv.messaging.rabbitmq.enabled`                 |
| `SPRING_AI_OLLAMA_BASE_URL`           | `http://localhost:11434` | Ollama server URL                                         |
| `SPRING_AI_OLLAMA_CHAT_OPTIONS_MODEL` | `llama3.2`               | Model to use (must be pulled in Ollama first)             |
| `ROLLOUT_MODE`                        | `MULTI_TENANT`           | Platform rollout mode                                     |

> Copy `.env.example` to `.env.local` / `.env.uat` / `.env.prd` and fill in values per environment.
> The local Compose stack publishes MinIO on host port `9002` (console on `9003`) — set `OBJECTSTORAGE_ENDPOINT=http://localhost:9002` when running the service outside Docker.

## Maven Commands

```bash
# Build and test (skip Checkstyle during development)
./mvnw clean verify -Dcheckstyle.skip=true

# Run tests only
./mvnw test -Dcheckstyle.skip=true

# Explicit Checkstyle check
./mvnw checkstyle:check

# Coverage report → target/site/jacoco/index.html
./mvnw jacoco:report

# Production build
./mvnw clean package -Pproduction
```

## Docker

```bash
# Build image
docker build -t iqkv/docintelligence-salesroom-service:latest .

# Run with full platform stack
docker compose -f compose.container.yaml up -d
```

## Monitoring

| Endpoint                   | Description                      |
| :------------------------- | :------------------------------- |
| `GET /actuator/health`     | Liveness + readiness probes      |
| `GET /actuator/info`       | Build info and platform metadata |
| `GET /actuator/metrics`    | Application metrics              |
| `GET /actuator/prometheus` | Prometheus scrape endpoint       |
| `GET /swagger-ui.html`     | API documentation                |

## Project Structure

```
src/main/java/com/iqkv/docintelligence/salesroomservice/
├── board/           # Boards and board venues — the core deal entity; ownership + lifecycle guards
├── participant/     # Client-side participants and email-gate tracking
├── plan/            # Plan-of-record items with owner side and due dates
├── form/            # Form field answers (upsert on board + field key)
├── comment/         # Two-sided Q&A and internal planner notes (author-gated)
├── selection/       # Per-participant per-venue selection state (validated against board)
├── activity/        # Append-only engagement activity feed
├── approval/        # Immutable approval snapshot — service-built, SHA-256 hashed
├── ping/            # Reference slice — probes for the three security tiers
├── infrastructure/  # Cross-cutting concerns: config, security, messaging, persistence
└── shared/          # Cross-slice kernel — common exceptions and utilities
```

New domain features go in as sibling packages — one package per feature slice, holding its REST resource, service contract and implementation, DTOs and slice exceptions.

## License

This project is licensed under the Apache License. See the [LICENSE](LICENSE) file for details.

## Contributing

Please read our [Contributing Guidelines](.github/CONTRIBUTING.md) and [Code of Conduct](.github/CODE_OF_CONDUCT.md).

---

## Architecture

- **Venue library** — owned by `docintelligence-catalog-service` and read straight from the shared database via the `com.iqkv:docintelligence-venue` data layer; a board projects the venues it references one-to-one (a board venue on its catalog venue) and one-to-many (the board on every venue it references) with their children — computed live, read-only; this service stores only salesroom-scoped records
- **API tiers** — public (`/ping`), tenant (JWT + resolved tenant context), and platform admin (`PLATFORM_ADMIN`); mirrored per feature slice
- **Ownership** — every mutation resolves the owning board and checks `created_by` against the JWT `user_id` claim, with a `TENANT_OWNER` / `ADMIN` override; nested rows resolve through `findByBoardIdAndId` so cross-board ids 404 rather than leak
- **Lifecycle** — `APPROVED` and `ARCHIVED` boards reject mutations, keeping the frozen approval snapshot truthful
- **Unforgeable approval** — the snapshot is assembled by the service from live board, venue and participant rows and hashed with SHA-256; nothing content-bearing is accepted from the request
- **Security** — Spring Security + OAuth2 Resource Server; RS256 JWT validated through the IAM JWKS endpoint (deployed) or a classpath PEM key (local dev / tests); `@PreAuthorize` on protected endpoints
- **Multi-tenancy** — `ROLLOUT_MODE` (`MULTI_TENANT` | `SINGLE_TENANT`) — must be identical across all platform services; salesroom data lives in a `t_{tenantKey}` schema alongside the catalog tables
- **Persistence** — MyBatis with XML mappers + PostgreSQL; Liquibase manages system and per-tenant schema migrations; ten tenant changesets ship in `db/changelog/tenant/`
- **Design rules** — venue ids and asset keys are stored as plain values with no database foreign keys crossing the service boundary; board content is label/value data stored as jsonb so templates are code, not database rows
- **Object storage** — MinIO S3-compatible client (`OBJECTSTORAGE_*`); the `salesroom-assets` bucket stays private and clients receive presigned URLs
- **Messaging** — RabbitMQ consumer for IAM tenant provisioning events (`tenant.created` / `tenant.updated`) bound to the shared `iqkv.events` exchange; `iqkv.messaging.rabbitmq.enabled` toggle — disabled in base profile, enabled per environment
- **AI** — Ollama connectivity configured via `spring.ai.ollama.*`; no AI feature slice ships yet
- **Observability** — Micrometer + Prometheus; structured JSON logging with Logstash encoder; health probes for Kubernetes readiness/liveness
- **Quality tools** — Checkstyle, JaCoCo (60% gate), ArchUnit, commit convention enforcement

> See [AGENTS.md](AGENTS.md) for repository structure, feature-slice conventions, and agent guidelines.
