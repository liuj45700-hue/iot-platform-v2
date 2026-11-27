-- 第 1 轮还没有业务表。
-- 这个基线迁移的作用是验证：
-- 1. 应用确实能连接 PostgreSQL；
-- 2. Flyway 会创建并记录 flyway_schema_history；
-- 3. 后续所有业务表都必须通过新的 V...sql 追加，而不是 Hibernate ddl-auto=update。

SELECT 1;
