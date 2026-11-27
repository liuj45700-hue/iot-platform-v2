# Handling a Refresh-Token Reuse Event

When the audit trail records `REFRESH_REUSE_DETECTED`:

1. The application has already revoked the token family; do not restore it manually.
2. The user must sign in again; refresh tokens in the revoked family can no longer be used.
3. Correlate logs using the trace ID, user ID, tenant ID, client IP, and event time.
4. Check whether concurrent refresh requests caused the event; clients should serialize refresh operations.
5. If credential leakage is suspected, revoke all sessions for the affected user, reset the password, and rotate any related client credentials.
6. Never log or request plaintext access or refresh tokens.
