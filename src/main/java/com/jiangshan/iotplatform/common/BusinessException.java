package com.jiangshan.iotplatform.common;

import org.springframework.http.HttpStatus;

import java.util.Objects;

/**
 * 可预期的业务异常基类。
 *
 * <p>业务代码只说明“发生了什么”，HTTP 层由 GlobalExceptionHandler 统一转换成
 * RFC 9457 ProblemDetail，避免每个 Controller 重复 try/catch。</p>
 */
public final class BusinessException extends RuntimeException {

    private final HttpStatus status;
    private final String errorCode;

    public BusinessException(HttpStatus status, String errorCode, String message) {
        super(message);
        this.status = Objects.requireNonNull(status, "status must not be null");
        this.errorCode = requireText(errorCode, "errorCode");
    }

    public HttpStatus status() {
        return status;
    }

    public String errorCode() {
        return errorCode;
    }

    private static String requireText(String value, String fieldName) {
        if (value == null || value.isBlank()) {
            throw new IllegalArgumentException(fieldName + " must not be blank");
        }
        return value;
    }
}
