package com.example.backend.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.example.backend.entity.Project;
import com.example.backend.exception.ProjectNotFoundException;
import com.example.backend.mapper.ProjectMapper;
import com.example.backend.service.ProjectService;
import com.example.backend.util.ResponseBuilder;
import com.example.backend.vo.ProjectVO;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

/**
 * 项目服务实现类
 */
@Slf4j
@Service
public class ProjectServiceImpl extends ServiceImpl<ProjectMapper, Project> implements ProjectService {

    @Override
    public IPage<Project> pageProjects(Page<Project> page, String keyword) {
        LambdaQueryWrapper<Project> queryWrapper = new LambdaQueryWrapper<>();
        
        // 只查询未删除的数据
        queryWrapper.eq(Project::getDeleted, 0);
        
        // 关键词搜索
        if (StringUtils.hasText(keyword)) {
            queryWrapper.and(wrapper -> 
                wrapper.like(Project::getName, keyword)
                      .or()
                      .like(Project::getOwner, keyword)
            );
        }
        
        // 按创建时间倒序排列
        queryWrapper.orderByDesc(Project::getCreatedAt);
        
        return this.page(page, queryWrapper);
    }

    @Override
    public ProjectVO getProjectVOById(Long id) {
        Project project = checkProjectExists(id);
        return ResponseBuilder.buildProjectVO(project);
    }

    @Override
    public ProjectVO createProject(Project project) {
        this.save(project);
        // 查询完整信息返回
        Project savedProject = this.getById(project.getId());
        log.info("项目创建成功，ID: {}", savedProject.getId());
        return ResponseBuilder.buildProjectVO(savedProject);
    }

    @Override
    public ProjectVO updateProject(Project project) {
        this.updateById(project);
        // 查询完整信息返回
        Project updatedProject = this.getById(project.getId());
        log.info("项目更新成功，ID: {}", updatedProject.getId());
        return ResponseBuilder.buildProjectVO(updatedProject);
    }

    @Override
    public boolean deleteProject(Long id) {
        Project project = this.getById(id);
        if (project == null || project.getDeleted() == 1) {
            throw new ProjectNotFoundException("项目不存在或已被删除，ID: " + id);
        }
        boolean result = this.removeById(id);
        if (result) {
            log.info("项目删除成功，ID: {}", project.getId());
        }
        return result;
    }

    @Override
    public Project checkProjectExists(Long id) {
        Project project = this.getById(id);
        if (project == null || project.getDeleted() == 1) {
            throw new ProjectNotFoundException("项目不存在或已被删除，ID: " + id);
        }
        return project;
    }
}