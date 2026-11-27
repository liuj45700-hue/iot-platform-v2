package com.jiangshan.iotplatform.common.error;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.ConstraintViolation;
import jakarta.validation.ConstraintViolationException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.slf4j.MDC;
import org.springframework.http.HttpStatus;
import org.springframework.http.ProblemDetail;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.servlet.resource.NoResourceFoundException;

import com.jiangshan.iotplatform.common.BusinessException;
import com.jiangshan.iotplatform.common.tracing.TraceIdFilter;

import java.net.URI;
import java.time.Instant;
import java.util.Comparator;
import java.util.List;

/**
 * 全局异常出口。
 *
 * <p>所有失败都返回正确 HTTP 状态码和 RFC 9457 ProblemDetail。
 * 客户端根据稳定的 errorCode 判断，不解析中文 detail。</p>
 */
@RestControllerAdvice
public class GlobalExceptionHandler {

    private static final Logger log = LoggerFactory.getLogger(GlobalExceptionHandler.class);

    @ExceptionHandler(MethodArgumentNotValidException.class)
    ResponseEntity<ProblemDetail> handleBodyValidation(
            MethodArgumentNotValidException exception,
            HttpServletRequest request
    ) {
        List<Violation> violations = exception.getBindingResult().getFieldErrors().stream()
                .sorted(Comparator.comparing(FieldError::getField))
                .map(error -> new Violation(error.getField(), safeMessage(error.getDefaultMessage())))
                .toList();

        ProblemDetail problem = createProblem(
                HttpStatus.UNPROCESSABLE_ENTITY,
                "请求参数校验失败",
                "common.validation_failed",
                "请根据 violations 修改请求参数",
                request
        );
        problem.setProperty("violations", violations);
        return ResponseEntity.status(HttpStatus.UNPROCESSABLE_ENTITY).body(problem);
    }

    @ExceptionHandler(ConstraintViolationException.class)
    ResponseEntity<ProblemDetail> handleConstraintValidation(
            ConstraintViolationException exception,
            HttpServletRequest request
    ) {
        List<Violation> violations = exception.getConstraintViolations().stream()
                .sorted(Comparator.comparing(violation -> violation.getPropertyPath().toString()))
                .map(this::toViolation)
                .toList();

        ProblemDetail problem = createProblem(
                HttpStatus.UNPROCESSABLE_ENTITY,
                "请求参数校验失败",
                "common.validation_failed",
                "请根据 violations 修改请求参数",
                request
        );
        problem.setProperty("violations", violations);
        return ResponseEntity.status(HttpStatus.UNPROCESSABLE_ENTITY).body(problem);
    }

    @ExceptionHandler(HttpMessageNotReadableException.class)
    ResponseEntity<ProblemDetail> handleUnreadableBody(
            HttpMessageNotReadableException exception,
            HttpServletRequest request
    ) {
        ProblemDetail problem = createProblem(
                HttpStatus.BAD_REQUEST,
                "请求体无法解析",
                "common.malformed_json",
                "请检查 JSON 格式和字段类型",
                request
        );
        return ResponseEntity.badRequest().body(problem);
    }

    @ExceptionHandler(BusinessException.class)
    ResponseEntity<ProblemDetail> handleBusinessException(
            BusinessException exception,
            HttpServletRequest request
    ) {
        ProblemDetail problem = createProblem(
                exception.status(),
                "业务请求未完成",
                exception.errorCode(),
                exception.getMessage(),
                request
        );
        return ResponseEntity.status(exception.status()).body(problem);
    }

    /**
     * URL 层的权限拒绝由 Spring Security FilterChain 输出 403；
     * @PreAuthorize 发生在 Controller 方法调用期间，会进入 MVC 异常处理器。
     * 如果不单独处理，它就会落入 Exception 兜底并被错误转换成 500。
     */
    @ExceptionHandler(AccessDeniedException.class)
    ResponseEntity<ProblemDetail> handleAccessDenied(
            AccessDeniedException exception,
            HttpServletRequest request
    ) {
        ProblemDetail problem = createProblem(
                HttpStatus.FORBIDDEN,
                "权限不足",
                "security.forbidden",
                "当前身份无权执行该操作",
                request
        );
        return ResponseEntity.status(HttpStatus.FORBIDDEN).body(problem);
    }

    /**
     * 浏览器会自动请求 favicon.ico；不存在的资源是 404，不应该被兜底处理成 500 ERROR。
     */
    @ExceptionHandler(NoResourceFoundException.class)
    ResponseEntity<ProblemDetail> handleNoResourceFound(
            NoResourceFoundException exception,
            HttpServletRequest request
    ) {
        ProblemDetail problem = createProblem(
                HttpStatus.NOT_FOUND,
                "资源不存在",
                "common.resource_not_found",
                "请求的资源不存在",
                request
        );
        return ResponseEntity.status(HttpStatus.NOT_FOUND).body(problem);
    }

    @ExceptionHandler(Exception.class)
    ResponseEntity<ProblemDetail> handleUnexpectedException(
            Exception exception,
            HttpServletRequest request
    ) {
        // 完整异常只写服务端日志；响应不泄露类名、SQL、路径和堆栈。
        log.error("Unexpected server error", exception);
        ProblemDetail problem = createProblem(
                HttpStatus.INTERNAL_SERVER_ERROR,
                "服务器内部错误",
                "common.internal_error",
                "服务器暂时无法完成请求，请携带 traceId 联系管理员",
                request
        );
        return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(problem);
    }

    private ProblemDetail createProblem(
            HttpStatus status,
            String title,
            String errorCode,
            String detail,
            HttpServletRequest request
    ) {
        ProblemDetail problem = ProblemDetail.forStatusAndDetail(status, detail);
        problem.setTitle(title);
        problem.setType(URI.create("urn:iot-platform:error:" + errorCode));
        problem.setInstance(URI.create(request.getRequestURI()));
        problem.setProperty("errorCode", errorCode);
        problem.setProperty("traceId", currentTraceId());
        problem.setProperty("timestamp", Instant.now().toString());
        return problem;
    }

    private Violation toViolation(ConstraintViolation<?> violation) {
        return new Violation(violation.getPropertyPath().toString(), safeMessage(violation.getMessage()));
    }

    private String safeMessage(String message) {
        return message == null ? "参数不合法" : message;
    }

    private String currentTraceId() {
        String traceId = MDC.get(TraceIdFilter.MDC_KEY);
        return traceId == null ? "none" : traceId;
    }

    private record Violation(String field, String message) {
    }
}
