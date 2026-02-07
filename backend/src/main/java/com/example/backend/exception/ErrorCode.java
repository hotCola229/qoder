package com.example.backend.exception;

import lombok.Getter;

/**
 * 错误码枚举
 */
@Getter
public enum ErrorCode {
    
    PARAM_VALIDATION_ERROR(40001, "参数校验失败"),
    PARAM_FORMAT_ERROR(40002, "请求参数格式/类型错误"),
    PROJECT_NOT_FOUND(40401, "项目不存在"),
    RATE_LIMIT_EXCEEDED(42901, "请求频率超出限制"),
    THIRD_PARTY_CALL_FAILED(50001, "调用第三方服务失败"),
    INTERNAL_ERROR(50000, "服务内部错误");

    private final Integer code;
    private final String message;

    ErrorCode(Integer code, String message) {
        this.code = code;
        this.message = message;
    }
}