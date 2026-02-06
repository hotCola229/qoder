package com.example.backend.controller;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.example.backend.dto.*;
import com.example.backend.entity.Project;
import com.example.backend.exception.BusinessException;
import com.example.backend.exception.ErrorCode;
import com.example.backend.service.ProjectService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.BeanUtils;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import javax.validation.Valid;

/**
 * 项目管理控制器
 */
@Slf4j
@RestController
@RequestMapping("/api/projects")
@RequiredArgsConstructor
@Validated
public class ProjectController {

    private final ProjectService projectService;

    /**
     * 创建项目
     */
    @PostMapping
    public ApiResponse<Project> createProject(@Valid @RequestBody ProjectCreateRequest request) {
        log.info("创建项目请求: {}", request);
        
        Project project = new Project();
        BeanUtils.copyProperties(request, project);
        
        projectService.save(project);
        
        // 查询完整信息返回
        Project savedProject = projectService.getById(project.getId());
        return ApiResponse.success(savedProject);
    }

    /**
     * 根据ID获取项目详情
     */
    @GetMapping("/{id}")
    public ApiResponse<Project> getProjectById(@PathVariable Long id) {
        log.info("查询项目详情，ID: {}", id);
        
        Project project = projectService.getById(id);
        
        // 检查项目是否存在且未被逻辑删除
        if (project == null || project.getDeleted() == 1) {
            throw new BusinessException(ErrorCode.PROJECT_NOT_FOUND);
        }
        
        return ApiResponse.success(project);
    }

    /**
     * 分页查询项目列表
     */
    @GetMapping
    public ApiResponse<IPage<Project>> listProjects(@Valid ProjectPageRequest pageRequest) {
        log.info("分页查询项目列表: page={}, size={}, keyword={}", 
                pageRequest.getPage(), pageRequest.getSize(), pageRequest.getKeyword());
        
        Page<Project> page = new Page<>(pageRequest.getPage(), pageRequest.getSize());
        IPage<Project> result = projectService.pageProjects(page, pageRequest.getKeyword());
        
        return ApiResponse.success(result);
    }

    /**
     * 更新项目
     */
    @PutMapping("/{id}")
    public ApiResponse<Project> updateProject(@PathVariable Long id, 
                                             @Valid @RequestBody ProjectUpdateRequest request) {
        log.info("更新项目，ID: {}, 请求: {}", id, request);
        
        // 检查项目是否存在且未被逻辑删除
        Project existingProject = projectService.getById(id);
        if (existingProject == null || existingProject.getDeleted() == 1) {
            throw new BusinessException(ErrorCode.PROJECT_NOT_FOUND);
        }
        
        Project project = new Project();
        BeanUtils.copyProperties(request, project);
        project.setId(id);
        
        projectService.updateById(project);
        
        // 查询完整信息返回
        Project updatedProject = projectService.getById(id);
        return ApiResponse.success(updatedProject);
    }

    /**
     * 逻辑删除项目
     */
    @DeleteMapping("/{id}")
    public ApiResponse<Void> deleteProject(@PathVariable Long id) {
        log.info("删除项目，ID: {}", id);
        
        // 检查项目是否存在且未被逻辑删除
        Project project = projectService.getById(id);
        if (project == null || project.getDeleted() == 1) {
            throw new BusinessException(ErrorCode.PROJECT_NOT_FOUND);
        }
        
        // 逻辑删除（MyBatis-Plus会自动更新deleted字段和updatedAt字段）
        projectService.removeById(id);
        
        return ApiResponse.success();
    }
}