package com.jiangshan.iotplatform.identity.internal.security;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.slf4j.MDC;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Component;
import tools.jackson.databind.json.JsonMapper;

import com.jiangshan.iotplatform.common.tracing.TraceIdFilter;

import java.io.IOException;
import java.time.Clock;
import java.util.LinkedHashMap;
import java.util.Map;

/** Security Filter 在 Controller 之前失败，不能依赖 @RestControllerAdvice，故统一在这里写 Problem JSON。 */
@Component
public class SecurityProblemWriter {

    private final JsonMapper jsonMapper;
    private final Clock clock;

    public SecurityProblemWriter(JsonMapper jsonMapper, Clock clock) {
        this.jsonMapper = jsonMapper;
        this.clock = clock;
    }

    public void write(
            HttpServletRequest request,
            HttpServletResponse response,
            HttpStatus status,
            String errorCode,
            String title,
            String detail
    ) throws IOException {
        response.setStatus(status.value());
        response.setContentType(MediaType.APPLICATION_PROBLEM_JSON_VALUE);
        response.setCharacterEncoding("UTF-8");

        Map<String, Object> problem = new LinkedHashMap<>();
        problem.put("type", "urn:iot-platform:error:" + errorCode);
        problem.put("title", title);
        problem.put("status", status.value());
        problem.put("detail", detail);
        problem.put("instance", request.getRequestURI());
        problem.put("errorCode", errorCode);
        problem.put("traceId", MDC.get(TraceIdFilter.MDC_KEY) == null
                ? "none" : MDC.get(TraceIdFilter.MDC_KEY));
        problem.put("timestamp", clock.instant().toString());
        jsonMapper.writeValue(response.getOutputStream(), problem);
    }
}
