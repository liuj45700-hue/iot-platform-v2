# ADR-0003: Use PostgreSQL as the V2 Primary Database

- **Status:** Accepted
- **Date:** 2026-08-11

## Context

The V2 design anticipates strong constraints, time-based partitioning, JSONB, reliable transactions, and concurrent claiming of background work. The previous project used MySQL, but V2 does not need to preserve legacy API or table compatibility.

## Decision

Use PostgreSQL 18 as the primary business database and manage schema changes with Flyway. Redis is reserved for short-lived state and caching; it is not the sole source of business truth.

## Consequences

- Local development requires PostgreSQL; Docker Compose is provided.
- Any legacy data that must be retained will require a separate migration process.
- PostgreSQL-specific capabilities may be used, while repository/port boundaries should limit technology leakage.
