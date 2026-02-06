package com.example.backend.dto;

import lombok.Data;
import javax.validation.constraints.*;

/**
 * 项目更新请求DTO
 */
@Data
public class ProjectUpdateRequest {

    /**
     * 项目名称
     */
    @NotBlank(message = "项目名称不能为空")
    @Size(max = 50, message = "项目名称长度不能超过50个字符")
    private String name;

    /**
     * 项目负责人
     */
    @Size(max = 50, message = "负责人姓名长度不能超过50个字符")
    private String owner;

    /**
     * 项目状态
     */
    @NotNull(message = "项目状态不能为空")
    @Min(value = 0, message = "项目状态只能是0、1、2")
    @Max(value = 2, message = "项目状态只能是0、1、2")
    private Integer status;
}