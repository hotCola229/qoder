package com.example.backend.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.time.LocalDateTime;

/**
 * 外部调用日志实体类
 */
@Data
@EqualsAndHashCode(callSuper = false)
@TableName("external_call_log")
public class ExternalCallLog {

    /**
     * 主键ID
     */
    @TableId(value = "id", type = IdType.AUTO)
    private Long id;

    /**
     * 追踪ID
     */
    @TableField("trace_id")
    private String traceId;

    /**
     * 请求ID
     */
    @TableField("request_id")
    private String requestId;

    /**
     * 服务标识
     */
    @TableField("service")
    private String service;

    /**
     * 目标URL
     */
    @TableField("target_url")
    private String targetUrl;

    /**
     * HTTP方法
     */
    @TableField("http_method")
    private String httpMethod;

    /**
     * 查询参数
     */
    @TableField("query_string")
    private String queryString;

    /**
     * HTTP状态码
     */
    @TableField("http_status")
    private Integer httpStatus;

    /**
     * 是否成功：0=失败，1=成功
     */
    @TableField("success")
    private Integer success;

    /**
     * 尝试次数
     */
    @TableField("attempt")
    private Integer attempt;

    /**
     * 耗时（毫秒）
     */
    @TableField("duration_ms")
    private Long durationMs;

    /**
     * 异常类型
     */
    @TableField("exception_type")
    private String exceptionType;

    /**
     * 异常消息
     */
    @TableField("exception_message")
    private String exceptionMessage;

    /**
     * 创建时间
     */
    @TableField(value = "created_at", fill = FieldFill.INSERT)
    private LocalDateTime createdAt;
}