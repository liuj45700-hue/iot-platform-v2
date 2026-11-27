package com.jiangshan.iotplatform.system.internal;

import com.jiangshan.iotplatform.common.PlatformProperties;
import com.jiangshan.iotplatform.system.SystemOperations;
import com.jiangshan.iotplatform.system.SystemSnapshot;
import com.jiangshan.iotplatform.system.ValidationCommand;
import com.jiangshan.iotplatform.system.ValidationResult;
import org.springframework.stereotype.Service;

import java.time.Clock;
import java.time.Instant;
import java.util.List;

/**
 * system 模块的应用服务实现。
 *
 * <p>Controller 负责 HTTP，应用服务负责编排用例。当前逻辑很小仍然保持分层，
 * 是为了后续业务复杂时不需要再把 Controller 拆开重写。</p>
 */
@Service
public class SystemApplicationService implements SystemOperations {

    private final PlatformProperties properties;
    private final Clock clock;

    public SystemApplicationService(PlatformProperties properties, Clock clock) {
        this.properties = properties;
        this.clock = clock;
    }

    @Override
    public SystemSnapshot currentStatus() {
        return new SystemSnapshot(
                properties.displayName(),
                properties.apiVersion(),
                properties.instanceId(),
                Instant.now(clock)
        );
    }

    @Override
    public ValidationResult validate(ValidationCommand command) {
        List<String> normalizedTags = command.tags().stream()
                .map(String::strip)
                .distinct()
                .sorted()
                .toList();

        return new ValidationResult(
                command.deviceName().strip(),
                command.sampleIntervalSeconds(),
                normalizeOptionalText(command.alertEmail()),
                normalizedTags,
                Instant.now(clock)
        );
    }

    private String normalizeOptionalText(String value) {
        if (value == null || value.isBlank()) {
            return null;
        }
        return value.strip();
    }
}
