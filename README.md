# IoT Platform V2

A Java/Spring Boot backend project exploring the infrastructure behind connected-device platforms. The current implementation focuses on a modular backend foundation, tenant-aware identity, authentication, and security-session management.

> **Project status:** this is an in-progress personal engineering project. The current version does **not** yet implement device registration, telemetry ingestion, fleet orchestration, robot control, or production deployment. Those are potential future development areas, not completed features.

## Why I built it

I wanted to understand how to structure a backend that could eventually support distributed IoT devices: clear module boundaries, tenant isolation, reliable authentication, operational health checks, and auditable security events. The project is being developed incrementally, with architecture decisions, integration tests, and API examples maintained alongside the implementation.

## Current capabilities

- **Modular monolith structure:** separates `common`, `system`, `identity`, `tenant`, and `audit` concerns, with explicit module boundaries.
- **Tenant-aware access control:** models tenants and memberships separately and checks tenant roles when accessing tenant-scoped resources.
- **Authentication:** issues short-lived JWT access tokens and rotating refresh tokens; refresh-token values are stored as hashes.
- **Password security:** uses Argon2id password hashing.
- **Login protection:** applies a Redis-backed login-failure rate limiter.
- **Security auditing:** records security events in a separate transaction so an audit record can survive rollback of the main operation.
- **Operational basics:** provides health/readiness endpoints, trace IDs, graceful shutdown, database migrations, and Prometheus metrics exposure.
- **Tests and API examples:** includes unit/integration tests and a Postman collection for the current API flows.

## Architecture

```mermaid
flowchart TB
    Client[Client / API Consumer] --> API[REST API Layer]
    API --> Identity[Identity Module]
    API --> Tenant[Tenant Module]
    API --> System[System Module]
    Identity --> Common[Common Module]
    Tenant --> Common
    System --> Common
    Identity --> Audit[Audit Module]
    Identity --> DB[(PostgreSQL)]
    Tenant --> DB
    Audit --> DB
    Identity --> Redis[(Redis)]
```

The diagram describes the current backend modules and infrastructure. It does not represent a completed device telemetry or fleet-management pipeline.

## Technology stack

- Java 21
- Spring Boot 4.1.0
- Spring Security / OAuth2 Resource Server / JOSE
- Spring Data JPA and Spring Data Redis
- PostgreSQL and Flyway
- Redis
- Spring Modulith
- Maven, JUnit, Spring Boot Test, Testcontainers
- Postman

## Run locally

### Prerequisites

- JDK 21
- Docker with Docker Compose
- Git

### Start dependencies

```bash
cp .env.example .env
docker compose up -d
```

On Windows PowerShell, copy the file with:

```powershell
Copy-Item .env.example .env
docker compose up -d
```

### Run tests

Linux/macOS:

```bash
./mvnw clean test
```

Windows:

```powershell
.\mvnw.cmd clean test
```

The integration tests use Testcontainers and may download container images on the first run.

### Start the application

Open the project in an IDE configured with JDK 21, or run:

```bash
./mvnw spring-boot:run
```

The default profile is `local`. The API listens on port `8080`; the management server listens on port `8081`.

## Useful local endpoints

| Method | Endpoint | Purpose |
|---|---|---|
| GET | `/api/v2/system/ping` | Basic application status |
| GET | `/livez` | Liveness probe |
| GET | `/readyz` | Readiness probe |
| GET | `http://localhost:8081/management/health` | Management health endpoint |
| POST | `/api/v2/auth/login` | Authenticate a demo user |
| POST | `/api/v2/auth/refresh` | Rotate a refresh token |
| POST | `/api/v2/auth/logout` | Revoke a refresh-token session |
| GET | `/api/v2/tenants/{tenantId}/memberships` | List memberships with tenant-admin authorization |

## Demo accounts

The `local` profile creates deterministic demo tenants and users for local testing. The credentials below are **demo-only** and must never be reused in a real environment:

| Role | Tenant slug | Email | Password |
|---|---|---|---|
| Tenant admin | `alpha-lab` | `admin@alpha.test` | `Admin-Pass-2026!` |
| Viewer | `alpha-lab` | `viewer@alpha.test` | `Viewer-Pass-2026!` |

Demo data is disabled in the production profile. Do not expose a local instance or these credentials to the public internet.

## Postman

Import [`postman/IoT-Platform-V2-Round2-Security.postman_collection.json`](postman/IoT-Platform-V2-Round2-Security.postman_collection.json) into Postman. The collection demonstrates login, tenant-scoped access, refresh-token rotation and reuse detection, logout, authorization failures, and login rate limiting.

## Repository guide

```text
src/main/java/     Application source code
src/main/resources/Configuration and Flyway migrations
src/test/          Unit and integration tests
docs/adr/          Architecture decision records
docs/architecture/ Module-boundary rules
docs/runbooks/     Local troubleshooting and security runbooks
postman/           Postman collection export
```

## Current limitations and next steps

The current milestone establishes backend and identity/security foundations. Planned extensions include device lifecycle management, telemetry ingestion, monitoring, alerting, and notification workflows. These will be implemented and documented as they become available.

## Notes

- Local fallback credentials and JWT configuration are for development only.
- Configure strong secrets, TLS, restricted network access, and production-grade infrastructure before any real deployment.
- This repository is a personal learning and engineering project, not a production-ready IoT service.
