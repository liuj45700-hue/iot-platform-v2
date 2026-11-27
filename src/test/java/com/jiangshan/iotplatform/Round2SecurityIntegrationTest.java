package com.jiangshan.iotplatform;

import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.web.server.LocalServerPort;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import org.testcontainers.containers.GenericContainer;
import org.testcontainers.postgresql.PostgreSQLContainer;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;
import org.testcontainers.utility.DockerImageName;

import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * 第 2 轮端到端安全测试：使用真实 PostgreSQL、Redis、HTTP 和 Spring Security FilterChain。
 */
@ActiveProfiles("test")
@Testcontainers(disabledWithoutDocker = true)
@SpringBootTest(
        webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT,
        properties = "management.server.port=0"
)
class Round2SecurityIntegrationTest {

    private static final String USER_AGENT = "iot-round2-integration-test";
    private static final Pattern ACCESS_TOKEN = Pattern.compile("\\\"accessToken\\\"\\s*:\\s*\\\"([^\\\"]+)\\\"");
    private static final Pattern REFRESH_TOKEN = Pattern.compile("\\\"refreshToken\\\"\\s*:\\s*\\\"([^\\\"]+)\\\"");

    @Container
    static final PostgreSQLContainer POSTGRES = new PostgreSQLContainer("postgres:18.4-alpine")
            .withDatabaseName("iot_platform_round2_test")
            .withUsername("test_user")
            .withPassword("test_password");

    @Container
    static final GenericContainer<?> REDIS = new GenericContainer<>(DockerImageName.parse("redis:8.2.8-alpine"))
            .withExposedPorts(6379);

    @DynamicPropertySource
    static void infrastructure(DynamicPropertyRegistry registry) {
        registry.add("spring.datasource.url", POSTGRES::getJdbcUrl);
        registry.add("spring.datasource.username", POSTGRES::getUsername);
        registry.add("spring.datasource.password", POSTGRES::getPassword);
        registry.add("spring.data.redis.host", REDIS::getHost);
        registry.add("spring.data.redis.port", () -> REDIS.getMappedPort(6379));
    }

    @LocalServerPort
    private int port;

    private final HttpClient httpClient = HttpClient.newHttpClient();

    @Test
    void missingAccessTokenMustReturn401ProblemDetail() throws Exception {
        HttpResponse<String> response = get("/api/v2/tenants/10000000-0000-0000-0000-000000000001/memberships", null);

        assertThat(response.statusCode()).isEqualTo(401);
        assertThat(response.body()).contains("security.unauthorized");
    }

    @Test
    void tenantAdminMayReadMembershipsInOwnTenant() throws Exception {
        TokenResponse admin = login("alpha-lab", "admin@alpha.test", "Admin-Pass-2026!");

        HttpResponse<String> response = get(
                "/api/v2/tenants/10000000-0000-0000-0000-000000000001/memberships",
                admin.accessToken()
        );

        assertThat(response.statusCode()).isEqualTo(200);
        assertThat(response.body()).contains("TENANT_ADMIN").contains("VIEWER");
    }

    @Test
    void viewerMustReceive403OnAdminMethod() throws Exception {
        TokenResponse viewer = login("alpha-lab", "viewer@alpha.test", "Viewer-Pass-2026!");

        HttpResponse<String> response = get(
                "/api/v2/tenants/10000000-0000-0000-0000-000000000001/memberships",
                viewer.accessToken()
        );

        assertThat(response.statusCode()).isEqualTo(403);
        assertThat(response.body()).contains("security.forbidden");
    }

    @Test
    void tenantAdminMustNotCrossTenantBoundary() throws Exception {
        TokenResponse admin = login("alpha-lab", "admin@alpha.test", "Admin-Pass-2026!");

        HttpResponse<String> response = get(
                "/api/v2/tenants/20000000-0000-0000-0000-000000000002/memberships",
                admin.accessToken()
        );

        assertThat(response.statusCode()).isEqualTo(403);
    }

    @Test
    void refreshMustRotateAndReuseMustRevokeWholeFamily() throws Exception {
        TokenResponse login = login("alpha-lab", "admin@alpha.test", "Admin-Pass-2026!");
        HttpResponse<String> firstRefresh = post("/api/v2/auth/refresh",
                "{\"refreshToken\":\"" + login.refreshToken() + "\"}", null);
        assertThat(firstRefresh.statusCode()).isEqualTo(200);
        assertThat(firstRefresh.headers().firstValue("Cache-Control").orElse(""))
                .contains("no-store");
        TokenResponse rotated = parseTokens(firstRefresh.body());
        assertThat(rotated.refreshToken()).isNotEqualTo(login.refreshToken());

        HttpResponse<String> reuse = post("/api/v2/auth/refresh",
                "{\"refreshToken\":\"" + login.refreshToken() + "\"}", null);
        assertThat(reuse.statusCode()).isEqualTo(401);
        assertThat(reuse.body()).contains("identity.refresh_token_reused");

        HttpResponse<String> childAfterFamilyRevocation = post("/api/v2/auth/refresh",
                "{\"refreshToken\":\"" + rotated.refreshToken() + "\"}", null);
        assertThat(childAfterFamilyRevocation.statusCode()).isEqualTo(401);
    }

    @Test
    void logoutMustRevokeRefreshFamily() throws Exception {
        TokenResponse login = login("alpha-lab", "admin@alpha.test", "Admin-Pass-2026!");

        HttpResponse<String> logout = post("/api/v2/auth/logout",
                "{\"refreshToken\":\"" + login.refreshToken() + "\"}", null);
        assertThat(logout.statusCode()).isEqualTo(204);

        HttpResponse<String> refresh = post("/api/v2/auth/refresh",
                "{\"refreshToken\":\"" + login.refreshToken() + "\"}", null);
        assertThat(refresh.statusCode()).isEqualTo(401);
    }

    @Test
    void sixthInvalidLoginMustBeRateLimited() throws Exception {
        String body = """
                {"tenantSlug":"alpha-lab","email":"rate-limit-user@example.test","password":"Wrong-Pass-2026!"}
                """;
        for (int attempt = 1; attempt <= 5; attempt++) {
            assertThat(post("/api/v2/auth/login", body, null).statusCode()).isEqualTo(401);
        }
        HttpResponse<String> blocked = post("/api/v2/auth/login", body, null);
        assertThat(blocked.statusCode()).isEqualTo(429);
        assertThat(blocked.body()).contains("identity.login_rate_limited");
    }

    private TokenResponse login(String tenant, String email, String password) throws Exception {
        String body = "{\"tenantSlug\":\"" + tenant + "\",\"email\":\"" + email
                + "\",\"password\":\"" + password + "\"}";
        HttpResponse<String> response = post("/api/v2/auth/login", body, null);
        assertThat(response.statusCode()).isEqualTo(200);
        assertThat(response.headers().firstValue("Cache-Control").orElse(""))
                .contains("no-store");
        return parseTokens(response.body());
    }

    private HttpResponse<String> get(String path, String accessToken) throws Exception {
        HttpRequest.Builder builder = HttpRequest.newBuilder(URI.create(baseUrl() + path))
                .header("X-Trace-Id", "round2-integration-test")
                .header("User-Agent", USER_AGENT)
                .GET();
        if (accessToken != null) {
            builder.header("Authorization", "Bearer " + accessToken);
        }
        return httpClient.send(builder.build(), HttpResponse.BodyHandlers.ofString());
    }

    private HttpResponse<String> post(String path, String json, String accessToken) throws Exception {
        HttpRequest.Builder builder = HttpRequest.newBuilder(URI.create(baseUrl() + path))
                .header("Content-Type", "application/json")
                .header("X-Trace-Id", "round2-integration-test")
                .header("User-Agent", USER_AGENT)
                .POST(HttpRequest.BodyPublishers.ofString(json));
        if (accessToken != null) {
            builder.header("Authorization", "Bearer " + accessToken);
        }
        return httpClient.send(builder.build(), HttpResponse.BodyHandlers.ofString());
    }

    private TokenResponse parseTokens(String json) {
        return new TokenResponse(extract(ACCESS_TOKEN, json), extract(REFRESH_TOKEN, json));
    }

    private String extract(Pattern pattern, String value) {
        Matcher matcher = pattern.matcher(value);
        assertThat(matcher.find()).as("token field in response: %s", value).isTrue();
        return matcher.group(1);
    }

    private String baseUrl() {
        return "http://localhost:" + port;
    }

    private record TokenResponse(String accessToken, String refreshToken) {
    }
}
