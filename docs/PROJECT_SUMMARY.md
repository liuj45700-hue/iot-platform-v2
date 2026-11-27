# Project Summary

**IoT Platform V2** is an in-progress backend engineering project built with Java 21 and Spring Boot. The current milestone focuses on modular architecture, tenant-aware identity, authentication, refresh-token security, and operational foundations.

## Engineering work represented in this repository

- Defined module boundaries for a modular monolith.
- Implemented tenant, user, and membership persistence models.
- Implemented JWT access tokens and refresh-token rotation with reuse detection.
- Used Argon2id for password hashing and Redis for login-failure rate limiting.
- Added security audit persistence, database migrations, health probes, trace IDs, and automated tests.
- Documented architecture decisions, API examples, and operational runbooks.

## Relationship to IoT and robotics

The current codebase is backend infrastructure work. It does not yet include a device telemetry pipeline or robot fleet orchestration. The project's longer-term direction is to extend the platform with device lifecycle management, telemetry, monitoring, and alerting capabilities. This is an intended direction rather than a claim about implemented functionality.
