# ADR-0004: Short-Lived JWT Access Tokens and Rotating Refresh Tokens

- **Status:** Accepted

## Decision

- Access tokens are HS256 JWTs with a default lifetime of five minutes. Validation checks issuer, audience, time claims, and signature.
- Refresh tokens are 256-bit random opaque values with a default lifetime of 30 days.
- Only a SHA-256 digest of each refresh token is stored in the database.
- Each refresh operation issues a new refresh token and marks the previous token as used.
- Reuse of an already-used token revokes the entire token family, preventing a stolen token and the legitimate client from continuing to race.
- Logout revokes the refresh-token family. An already-issued access token can remain valid for at most five minutes.

## Rationale

Long-lived JWTs are difficult to revoke promptly. Looking up every API request in the database would also remove much of the low-coupling benefit of JWTs. Short-lived access tokens combined with persistent refresh-token state provide a balance between performance, revocation capability, and implementation complexity.

## Consequences

- Production deployments must protect JWT signing keys and establish a rotation procedure.
- Refresh operations require database transactions and concurrency control.
- Immediate access-token revocation would require an additional `jti` deny-list or opaque-token introspection.
