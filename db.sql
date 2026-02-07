-- 创建数据库（如果不存在）
CREATE DATABASE IF NOT EXISTS test CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;

-- 使用数据库
USE test;

-- 创建project表
CREATE TABLE IF NOT EXISTS project (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    name VARCHAR(50) NOT NULL,
    owner VARCHAR(50) NULL,
    status INT NOT NULL COMMENT '项目状态：0=DRAFT，1=ACTIVE，2=ARCHIVED',
    created_at DATETIME NOT NULL,
    updated_at DATETIME NOT NULL,
    deleted TINYINT NOT NULL DEFAULT 0 COMMENT '逻辑删除：0=未删除，1=已删除'
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='项目表';

-- 创建external_call_log表（用于记录外部调用日志）
CREATE TABLE IF NOT EXISTS external_call_log (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    trace_id VARCHAR(64) NOT NULL COMMENT '追踪ID',
    request_id VARCHAR(64) NULL COMMENT '请求ID',
    service VARCHAR(50) NOT NULL COMMENT '服务标识',
    target_url TEXT NOT NULL COMMENT '目标URL',
    http_method VARCHAR(10) NOT NULL COMMENT 'HTTP方法',
    query_string TEXT NULL COMMENT '查询参数',
    http_status INT NULL COMMENT 'HTTP状态码',
    success TINYINT NOT NULL DEFAULT 0 COMMENT '是否成功：0=失败，1=成功',
    attempt INT NOT NULL DEFAULT 1 COMMENT '尝试次数',
    duration_ms BIGINT NULL COMMENT '耗时（毫秒）',
    exception_type VARCHAR(50) NULL COMMENT '异常类型',
    exception_message TEXT NULL COMMENT '异常消息',
    created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    INDEX idx_trace_id (trace_id),
    INDEX idx_service_created_at (service, created_at),
    INDEX idx_success (success),
    INDEX idx_created_at (created_at)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='外部调用日志表';