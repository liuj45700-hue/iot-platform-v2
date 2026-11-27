# Troubleshooting Local Startup Failures

Check these items in order; do not delete data volumes as a first step:

1. Confirm `java -version` reports Java 21.
2. Confirm both the IDE Project SDK and Maven Runner JRE use Java 21.
3. Check whether PostgreSQL and Redis are healthy with `docker compose ps`.
4. Check whether ports 5432, 6379, 8080, or 8081 are already in use.
5. Inspect the earliest `Caused by` entry in the application startup log.
6. If PostgreSQL fails, verify `DB_URL`, `DB_USERNAME`, and `DB_PASSWORD`.
7. If Redis fails, verify `REDIS_HOST` and `REDIS_PORT`.
8. If Maven dependency resolution fails, reload the Maven project in the IDE and retry the build.

`docker compose down -v` deletes the local PostgreSQL and Redis data volumes. Use it only when you intentionally want to reset local development data.
