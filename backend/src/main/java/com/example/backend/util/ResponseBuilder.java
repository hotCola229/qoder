package com.example.backend.util;

import com.example.backend.dto.ApiResponse;
import com.example.backend.exception.ErrorCode;
import com.example.backend.vo.ProjectVO;
import com.example.backend.entity.Project;
import org.springframework.beans.BeanUtils;

/**
 * 响应构造工具类
 */
public class ResponseBuilder {

    /**
     * 构造项目VO
     * @param project 项目实体
     * @return 项目VO
     */
    public static ProjectVO buildProjectVO(Project project) {
        if (project == null) {
            return null;
        }
        ProjectVO vo = new ProjectVO();
        BeanUtils.copyProperties(project, vo);
        return vo;
    }

    /**
     * 构造成功响应
     * @param data 数据
     * @return ApiResponse
     */
    public static <T> ApiResponse<T> success(T data) {
        return ApiResponse.success(data);
    }

    /**
     * 构造成功响应（无数据）
     * @return ApiResponse
     */
    public static <T> ApiResponse<T> success() {
        return ApiResponse.success();
    }

    /**
     * 构造失败响应
     * @param errorCode 错误码
     * @return ApiResponse
     */
    public static <T> ApiResponse<T> error(ErrorCode errorCode) {
        return ApiResponse.error(errorCode);
    }

    /**
     * 构造失败响应
     * @param code 错误码
     * @param message 错误消息
     * @return ApiResponse
     */
    public static <T> ApiResponse<T> error(Integer code, String message) {
        return ApiResponse.error(code, message);
    }
}