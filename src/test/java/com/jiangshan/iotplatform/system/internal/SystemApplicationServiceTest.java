package com.jiangshan.iotplatform.system.internal;

import com.jiangshan.iotplatform.common.PlatformProperties;
import com.jiangshan.iotplatform.system.SystemSnapshot;
import com.jiangshan.iotplatform.system.ValidationCommand;
import com.jiangshan.iotplatform.system.ValidationResult;
import org.junit.jupiter.api.Test;

import java.time.Clock;
import java.time.Instant;
import java.time.ZoneOffset;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * 不启动 Spring 的快速单元测试。
 */
class SystemApplicationServiceTest {

    private static final Instant FIXED_TIME = Instant.parse("2026-08-11T12:00:00Z");

    private final SystemApplicationService service = new SystemApplicationService(
            new PlatformProperties("IoT Platform V2", "v2", "unit-test-01"),
            Clock.fixed(FIXED_TIME, ZoneOffset.UTC)
    );

    @Test
    void shouldReturnStableSystemSnapshot() {
        SystemSnapshot snapshot = service.currentStatus();

        assertThat(snapshot.serviceName()).isEqualTo("IoT Platform V2");
        assertThat(snapshot.apiVersion()).isEqualTo("v2");
        assertThat(snapshot.instanceId()).isEqualTo("unit-test-01");
        assertThat(snapshot.serverTime()).isEqualTo(FIXED_TIME);
    }

    @Test
    void shouldNormalizeCommandAfterHttpValidation() {
        ValidationCommand command = new ValidationCommand(
                "  rk3588 gateway  ",
                30,
                "  learner@example.com  ",
                List.of(" temperature ", "gateway", "gateway")
        );

        ValidationResult result = service.validate(command);

        assertThat(result.normalizedDeviceName()).isEqualTo("rk3588 gateway");
        assertThat(result.alertEmail()).isEqualTo("learner@example.com");
        assertThat(result.tags()).containsExactly("gateway", "temperature");
        assertThat(result.acceptedAt()).isEqualTo(FIXED_TIME);
    }
}
