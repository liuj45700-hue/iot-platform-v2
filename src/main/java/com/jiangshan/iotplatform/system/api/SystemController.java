package com.jiangshan.iotplatform.system.api;

import com.jiangshan.iotplatform.system.SystemOperations;
import com.jiangshan.iotplatform.system.SystemSnapshot;
import com.jiangshan.iotplatform.system.ValidationCommand;
import com.jiangshan.iotplatform.system.ValidationResult;
import jakarta.validation.Valid;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * 第 1 轮的教学接口。
 *
 * <p>Controller 只完成 HTTP DTO 与应用命令之间的转换，不处理数据库事务和业务规则。</p>
 */
@RestController
@RequestMapping(path = "/api/v2/system", produces = MediaType.APPLICATION_JSON_VALUE)
public class SystemController {

    private final SystemOperations systemOperations;

    public SystemController(SystemOperations systemOperations) {
        this.systemOperations = systemOperations;
    }

    @GetMapping("/ping")
    public SystemStatusResponse ping() {
        SystemSnapshot snapshot = systemOperations.currentStatus();
        return new SystemStatusResponse(
                "UP",
                snapshot.serviceName(),
                snapshot.apiVersion(),
                snapshot.instanceId(),
                snapshot.serverTime()
        );
    }

    @PostMapping(path = "/validation-demo", consumes = MediaType.APPLICATION_JSON_VALUE)
    @PreAuthorize("hasAnyRole('TENANT_ADMIN', 'OPERATOR')")
    public ResponseEntity<ValidationDemoResponse> validate(
            @Valid @RequestBody ValidationDemoRequest request
    ) {
        ValidationCommand command = new ValidationCommand(
                request.deviceName(),
                request.sampleIntervalSeconds(),
                request.alertEmail(),
                request.tags()
        );
        ValidationResult result = systemOperations.validate(command);

        ValidationDemoResponse response = new ValidationDemoResponse(
                "参数校验通过",
                result.normalizedDeviceName(),
                result.sampleIntervalSeconds(),
                result.alertEmail(),
                result.tags(),
                result.acceptedAt()
        );
        return ResponseEntity.ok(response);
    }
}
