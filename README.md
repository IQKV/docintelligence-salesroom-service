> ## What is this template all about?
>
> A production-ready starter kit that comes with the routine checks already in place — CI build, commit-message and pull-request title validation, and automated dependency updates. It lets you start from working functionality rather than wiring the basics from scratch.

---

# Document Intelligence Digital Sales Room

A multi-tenant, JWT-secured microservice on the iQ Key Value platform, backed by PostgreSQL, RabbitMQ, MinIO, and Ollama.

## What this service does

The Digital Sales Room powers the client-facing salesroom your buyers can actually use. Select venues from your library, generate a branded interactive page in one click, and send the link. Your client browses, asks questions, and approves — no PDF, no account, no back-and-forth. It is built for event agencies pitching venue shortlists to their clients.

**Brief to pitch in minutes** — pick venues, click Generate, send a link. Done before the client follows up.

**No client login required** — the client opens a link on any device, browses photos and floor plans, and approves.

**Questions in context** — the client comments on a specific venue; you answer right there, not scattered across email threads.

**Immutable approval record** — on approval, every field, file, and decision is locked with a timestamp. No disputes later.

**Pitches built from live catalog data** — boards project venues read straight from the shared catalog database through the `com.iqkv:docintelligence-venue` data layer already on the classpath: one-to-one (a board venue onto its catalog venue) and one-to-many (the board onto every venue it references, with their children), read-only and computed live. This service owns pitches, not the venue library.

**Ownership and lifecycle** — reads are open to any tenant member; every mutation is gated on the board's creator, with a `TENANT_OWNER` / `ADMIN` override, and approved boards are frozen. Nested rows resolve strictly within their board, so a cross-board id returns 404 rather than leaking. A board moves `DRAFT` → `SHARED` → `APPROVED` → `ARCHIVED`.

**Platform plumbing** — three security tiers (public, tenant JWT, platform admin); multi-tenant isolation from the `X-Tenant-ID` header or the JWT `tenant_id` claim; PostgreSQL via MyBatis with Liquibase migrations on the same database as `docintelligence-catalog-service`; a private `salesroom-assets` bucket on MinIO with presigned URLs; a RabbitMQ consumer for IAM tenant provisioning events; Spring AI Ollama pre-wired; and Micrometer/Prometheus observability with structured JSON logs. The codebase is laid out as one package per vertical feature slice — `ping` ships as the reference slice and all eight domain slices are implemented — with Checkstyle, JaCoCo, ArchUnit, Husky hooks and commitlint enforcing quality.

## Quick Links

- [API Documentation](./docs/api/README.md)
- [Architecture Overview](./docs/architecture/README.md)
- [Deployment Guide](./docs/deployment/README.md)
- [Contributing Guidelines](.github/CONTRIBUTING.md)

## API

Base path: `/api/v1/salesroom`. All domain endpoints require a valid JWT and a resolved tenant context.

**Authorization model** — reads are open to any tenant member (`MEMBER`, `TENANT_OWNER`, `ADMIN`); mutations are gated on the board's creator, with a `TENANT_OWNER` / `ADMIN` override; `DELETE` endpoints require `TENANT_OWNER` or `ADMIN` at the Spring Security level. `/admin/**` paths require `PLATFORM_ADMIN`, bypass the ownership rules, and are scoped to the tenant named in the `{tenantKey}` path variable. Nested resources resolve strictly within their `{boardId}` — a cross-board id returns `404` — and boards in `APPROVED` or `ARCHIVED` status reject mutations with `400`.

**Auth legend:** `member` = any tenant authority · `creator / override` = board creator or `TENANT_OWNER` / `ADMIN` · `owner / admin` = `TENANT_OWNER` or `ADMIN` only (Spring Security enforced) · `author / override` = the comment's author or `TENANT_OWNER` / `ADMIN`

### Endpoint groups

| Group                                                                 | Base path                        | Auth                          |
| :-------------------------------------------------------------------- | :------------------------------- | :---------------------------- |
| [Ping](./docs/api/README.md#ping-reachability-probes)                 | `/ping`                          | mixed                         |
| [Boards](./docs/api/README.md#boards)                                 | `/boards`                        | `member` / `creator` override |
| [Participants](./docs/api/README.md#participants)                     | `/boards/{boardId}/participants` | `member` / `creator` override |
| [Plan of record](./docs/api/README.md#plan-of-record)                 | `/boards/{boardId}/plan`         | `member` / `creator` override |
| [Form answers](./docs/api/README.md#form-answers)                     | `/boards/{boardId}/form`         | `member` / `creator` override |
| [Comments](./docs/api/README.md#comments)                             | `/boards/{boardId}/comments`     | `member` / `author` override  |
| [Selections](./docs/api/README.md#selections)                         | `/boards/{boardId}/selections`   | `member` / `creator` override |
| [Activity](./docs/api/README.md#activity)                             | `/boards/{boardId}/activity`     | `member`                      |
| [Approval](./docs/api/README.md#approval)                             | `/boards/{boardId}/approval`     | `member` / `creator` override |
| [Platform admin surface](./docs/api/README.md#platform-admin-surface) | `/admin/{tenantKey}/boards`      | `PLATFORM_ADMIN`              |

Full endpoint tables with request/response details: [docs/api/README.md](./docs/api/README.md)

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
