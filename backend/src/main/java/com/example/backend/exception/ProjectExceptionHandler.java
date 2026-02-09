package com.example.backend.exception;

import com.example.backend.dto.ApiResponse;
import com.example.backend.util.ResponseBuilder;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

/**
 * 项目模块专用异常处理器
 */
@Slf4j
@RestControllerAdvice(basePackages = "com.example.backend.controller")
public class ProjectExceptionHandler {

    /**
     * 处理项目不存在异常
     */
    @ExceptionHandler(ProjectNotFoundException.class)
    public ApiResponse<Void> handleProjectNotFound(ProjectNotFoundException ex) {
        log.warn("项目不存在: {}", ex.getMessage());
        return ResponseBuilder.error(ErrorCode.PROJECT_NOT_FOUND);
    }

    /**
     * 处理项目参数校验异常
     */
    @ExceptionHandler(ProjectValidationException.class)
    public ApiResponse<Void> handleProjectValidation(ProjectValidationException ex) {
        log.warn("项目参数校验失败: {}", ex.getMessage());
        return ResponseBuilder.error(ErrorCode.PARAM_VALIDATION_ERROR.getCode(), ex.getMessage());
    }
}