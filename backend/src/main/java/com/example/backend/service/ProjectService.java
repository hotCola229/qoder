package com.example.backend.service;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.IService;
import com.example.backend.entity.Project;

/**
 * 项目服务接口
 */
public interface ProjectService extends IService<Project> {
    
    /**
     * 分页查询项目列表
     * @param page 分页对象
     * @param keyword 关键词（可匹配name或owner）
     * @return 分页结果
     */
    IPage<Project> pageProjects(Page<Project> page, String keyword);
}