# Architecture Overview

## Architectural style

The application currently uses a modular monolith. Each business capability has a public package-level API and keeps implementation details in an `internal` package. Controllers translate HTTP requests into application commands; business rules and persistence remain behind module interfaces.

## Current modules

- `common`: shared configuration, business exceptions, global error handling, and trace-ID propagation.
- `system`: application status and a small validation demonstration endpoint.
- `identity`: user authentication, password hashing, access-token issuance, refresh-token lifecycle, and login rate limiting.
- `tenant`: tenant and membership models plus tenant-role authorization.
- `audit`: persistence of security audit events.

## Infrastructure

- PostgreSQL stores tenant, membership, user, refresh-token, and audit data.
- Redis supports login-failure rate limiting.
- Flyway owns schema migrations; Hibernate validates the schema rather than generating it.
- Spring Boot Actuator exposes health/readiness information and Prometheus metrics.

## Scope boundary

Device registration, telemetry ingestion, fleet orchestration, and robot control are not implemented in the current milestone. The architecture is intended to provide a foundation that can be extended in those directions.
