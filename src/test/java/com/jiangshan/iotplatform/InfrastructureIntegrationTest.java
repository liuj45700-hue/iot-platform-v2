package com.jiangshan.iotplatform;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import org.testcontainers.containers.GenericContainer;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;
import org.testcontainers.postgresql.PostgreSQLContainer;
import org.testcontainers.utility.DockerImageName;

import java.time.Duration;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * 使用真实 PostgreSQL 和 Redis 容器验证配置、Flyway 和连接。
 *
 * <p>电脑没有启动 Docker 时自动跳过，普通单元测试仍可运行。</p>
 */
@ActiveProfiles("test")
@Testcontainers(disabledWithoutDocker = true)
// 第 2 轮加入 SecurityFilterChain 后需要 Servlet Web 上下文提供 HttpSecurity。
// MOCK 不会真的占用端口，但能让安全配置和基础设施一起完成启动校验。
@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.MOCK)
class InfrastructureIntegrationTest {

    @Container
    static final PostgreSQLContainer POSTGRES = new PostgreSQLContainer("postgres:18.4-alpine")
            .withDatabaseName("iot_platform_test")
            .withUsername("test_user")
            .withPassword("test_password");

    @Container
    static final GenericContainer<?> REDIS = new GenericContainer<>(DockerImageName.parse("redis:8.2.8-alpine"))
            .withExposedPorts(6379);

    @DynamicPropertySource
    static void registerInfrastructureProperties(DynamicPropertyRegistry registry) {
        registry.add("spring.datasource.url", POSTGRES::getJdbcUrl);
        registry.add("spring.datasource.username", POSTGRES::getUsername);
        registry.add("spring.datasource.password", POSTGRES::getPassword);
        registry.add("spring.data.redis.host", REDIS::getHost);
        registry.add("spring.data.redis.port", () -> REDIS.getMappedPort(6379));
    }

    @Autowired
    private JdbcClient jdbcClient;

    @Autowired
    private StringRedisTemplate redisTemplate;

    @Test
    void postgresAndRedisShouldBeUsable() {
        Integer databaseResult = jdbcClient.sql("SELECT 1")
                .query(Integer.class)
                .single();

        redisTemplate.opsForValue().set("iot:v2:test:round1", "ok", Duration.ofSeconds(10));
        String redisResult = redisTemplate.opsForValue().get("iot:v2:test:round1");

        assertThat(databaseResult).isEqualTo(1);
        assertThat(redisResult).isEqualTo("ok");
    }
}
