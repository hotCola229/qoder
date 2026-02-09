package com.example.backend.service;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.IService;
import com.example.backend.entity.Project;
import com.example.backend.vo.ProjectVO;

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
    
    /**
     * 根据ID获取项目详情（VO形式）
     * @param id 项目ID
     * @return 项目VO
     */
    ProjectVO getProjectVOById(Long id);
    
    /**
     * 创建项目并返回VO
     * @param project 项目实体
     * @return 项目VO
     */
    ProjectVO createProject(Project project);
    
    /**
     * 更新项目并返回VO
     * @param project 项目实体
     * @return 项目VO
     */
    ProjectVO updateProject(Project project);
    
    /**
     * 删除项目
     * @param id 项目ID
     * @return 是否删除成功
     */
    boolean deleteProject(Long id);
    
    /**
     * 检查项目是否存在且未被删除
     * @param id 项目ID
     * @return 项目实体
     * @throws com.example.backend.exception.ProjectNotFoundException 如果项目不存在
     */
    Project checkProjectExists(Long id);
}