package com.example.backend.dto;

import lombok.Data;

import javax.validation.constraints.Max;
import javax.validation.constraints.Min;
import javax.validation.constraints.NotBlank;
import javax.validation.constraints.Size;

/**
 * 字典查询请求DTO
 */
@Data
public class DictQueryRequest {

    /**
     * 页码，从1开始
     */
    @Min(value = 1, message = "pageNum必须大于等于1")
    private Integer pageNum;

    /**
     * 页面大小，1-100之间
     */
    @Min(value = 1, message = "pageSize必须大于等于1")
    @Max(value = 100, message = "pageSize必须小于等于100")
    private Integer pageSize;

    /**
     * 字典类型，非空，长度不超过50
     */
    @NotBlank(message = "dictType不能为空")
    @Size(max = 50, message = "dictType长度不能超过50")
    private String dictType;
}