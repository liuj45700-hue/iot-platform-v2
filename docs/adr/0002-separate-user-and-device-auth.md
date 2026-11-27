# ADR-0002: Separate User and Device Authentication

- **Status:** Accepted; device authentication is planned for a later milestone
- **Date:** 2026-08-11

## Context

Human users (for example, a web client or Postman) and edge gateways such as an RK3588 device have different identities, permissions, credential-storage capabilities, and threat surfaces. Reusing one token type would increase the impact of credential leakage and make independent rate limiting and key rotation harder.

## Decision

- User-facing APIs use `/api/v2/**`.
- A future device API is reserved under `/device-api/v2/**`.
- User authentication uses short-lived access tokens and rotating refresh sessions.
- The planned gateway authentication will use separate HMAC credentials, with mutual TLS as a possible later extension.

## Consequences

Separate authentication paths will require additional implementation, but should make authorization boundaries, auditing, and failure handling clearer. Device authentication is not implemented in the current milestone.
