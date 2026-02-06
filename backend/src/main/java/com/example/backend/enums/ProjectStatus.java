package com.example.backend.enums;

/**
 * 项目状态枚举
 */
public enum ProjectStatus {
    DRAFT(0, "草稿"),
    ACTIVE(1, "激活"),
    ARCHIVED(2, "归档");

    private final Integer code;
    private final String description;

    ProjectStatus(Integer code, String description) {
        this.code = code;
        this.description = description;
    }

    public Integer getCode() {
        return code;
    }

    public String getDescription() {
        return description;
    }

    /**
     * 根据code获取枚举
     */
    public static ProjectStatus fromCode(Integer code) {
        for (ProjectStatus status : ProjectStatus.values()) {
            if (status.getCode().equals(code)) {
                return status;
            }
        }
        throw new IllegalArgumentException("无效的状态码: " + code);
    }
}