package com.example.backend.exception;

/**
 * 项目参数校验异常
 */
public class ProjectValidationException extends RuntimeException {
    
    public ProjectValidationException(String message) {
        super(message);
    }
    
    public ProjectValidationException(String message, Throwable cause) {
        super(message, cause);
    }
}