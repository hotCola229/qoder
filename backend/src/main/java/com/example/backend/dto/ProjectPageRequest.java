package com.example.backend.dto;

import lombok.Data;
import javax.validation.constraints.Max;
import javax.validation.constraints.Min;
import javax.validation.constraints.Positive;

/**
 * 项目分页查询参数
 */
@Data
public class ProjectPageRequest {

    /**
     * 当前页码，从1开始
     */
    @Positive(message = "页码必须大于0")
    @Min(value = 1, message = "页码最小为1")
    private Integer page = 1;

    /**
     * 每页大小
     */
    @Positive(message = "页面大小必须大于0")
    @Min(value = 1, message = "页面大小最小为1")
    @Max(value = 100, message = "页面大小最大为100")
    private Integer size = 10;

    /**
     * 搜索关键词
     */
    private String keyword;
}