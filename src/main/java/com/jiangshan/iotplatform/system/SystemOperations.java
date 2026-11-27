package com.jiangshan.iotplatform.system;

/**
 * system 模块公开给 HTTP 层或其他模块使用的入口。
 *
 * <p>调用方依赖这个接口，而不是依赖 internal 中的实现类。</p>
 */
public interface SystemOperations {

    SystemSnapshot currentStatus();

    ValidationResult validate(ValidationCommand command);
}
