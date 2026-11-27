# ADR-0001: Adopt a Modular Monolith

- **Status:** Accepted
- **Date:** 2026-08-11

## Context

The intended platform may eventually include identity, devices, telemetry, monitoring, alerts, and notifications. Starting with microservices would immediately add deployment, networking, distributed-transaction, and tracing costs. A conventional layered monolith, however, can allow unrestricted dependencies between business areas.

## Decision

Deploy one Spring Boot application and organize its internals by business capability using Spring Modulith. Automated architecture tests verify module boundaries.

## Consequences

- Development, debugging, and transactions remain relatively simple.
- Modules must maintain clear public APIs and event boundaries.
- Existing boundaries may make future service extraction possible, but extraction is not an objective by itself.
