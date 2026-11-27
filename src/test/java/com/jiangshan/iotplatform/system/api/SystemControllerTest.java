package com.jiangshan.iotplatform.system.api;

import com.jiangshan.iotplatform.common.error.GlobalExceptionHandler;
import com.jiangshan.iotplatform.common.tracing.TraceIdFilter;
import com.jiangshan.iotplatform.system.SystemOperations;
import com.jiangshan.iotplatform.system.SystemSnapshot;
import com.jiangshan.iotplatform.system.ValidationCommand;
import com.jiangshan.iotplatform.system.ValidationResult;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

import java.time.Instant;

import static org.hamcrest.Matchers.hasSize;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/**
 * 只测试 HTTP 契约，不启动数据库和 Redis。
 */
class SystemControllerTest {

    private static final Instant FIXED_TIME = Instant.parse("2026-08-11T12:00:00Z");

    private MockMvc mockMvc;

    @BeforeEach
    void setUp() {
        SystemOperations fakeOperations = new FakeSystemOperations();
        SystemController controller = new SystemController(fakeOperations);

        this.mockMvc = MockMvcBuilders.standaloneSetup(controller)
                .setControllerAdvice(new GlobalExceptionHandler())
                .addFilters(new TraceIdFilter())
                .build();
    }

    @Test
    void pingShouldReuseSafeClientTraceId() throws Exception {
        mockMvc.perform(get("/api/v2/system/ping")
                        .header(TraceIdFilter.HEADER_NAME, "postman-round1-01"))
                .andExpect(status().isOk())
                .andExpect(header().string(TraceIdFilter.HEADER_NAME, "postman-round1-01"))
                .andExpect(jsonPath("$.status").value("UP"))
                .andExpect(jsonPath("$.apiVersion").value("v2"))
                .andExpect(jsonPath("$.serverTime").value("2026-08-11T12:00:00Z"));
    }

    @Test
    void invalidBodyShouldReturn422ProblemDetail() throws Exception {
        String invalidJson = """
                {
                  "deviceName": "",
                  "sampleIntervalSeconds": 1,
                  "alertEmail": "not-an-email",
                  "tags": []
                }
                """;

        mockMvc.perform(post("/api/v2/system/validation-demo")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(invalidJson))
                .andExpect(status().isUnprocessableEntity())
                .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_PROBLEM_JSON))
                .andExpect(jsonPath("$.errorCode").value("common.validation_failed"))
                .andExpect(jsonPath("$.traceId").isNotEmpty())
                .andExpect(jsonPath("$.violations", hasSize(3)));
    }

    @Test
    void validBodyShouldReturnNormalizedResult() throws Exception {
        String validJson = """
                {
                  "deviceName": "  rk3588-gateway-01  ",
                  "sampleIntervalSeconds": 30,
                  "alertEmail": "learner@example.com",
                  "tags": ["temperature", "gateway", "gateway"]
                }
                """;

        mockMvc.perform(post("/api/v2/system/validation-demo")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(validJson))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.message").value("参数校验通过"))
                .andExpect(jsonPath("$.normalizedDeviceName").value("rk3588-gateway-01"))
                .andExpect(jsonPath("$.tags", hasSize(2)));
    }

    private static final class FakeSystemOperations implements SystemOperations {

        @Override
        public SystemSnapshot currentStatus() {
            return new SystemSnapshot("IoT Platform V2", "v2", "test-01", FIXED_TIME);
        }

        @Override
        public ValidationResult validate(ValidationCommand command) {
            return new ValidationResult(
                    command.deviceName().strip(),
                    command.sampleIntervalSeconds(),
                    command.alertEmail(),
                    command.tags().stream().distinct().toList(),
                    FIXED_TIME
            );
        }
    }
}
