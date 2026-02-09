package com.example.backend.controller;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.example.backend.dto.*;
import com.example.backend.entity.Project;
import com.example.backend.service.ProjectService;
import com.example.backend.util.ResponseBuilder;
import com.example.backend.vo.ProjectVO;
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
    public ApiResponse<ProjectVO> createProject(@Valid @RequestBody ProjectCreateRequest request) {
        log.info("创建项目请求: {}", request);
        
        Project project = new Project();
        BeanUtils.copyProperties(request, project);
        
        ProjectVO result = projectService.createProject(project);
        return ResponseBuilder.success(result);
    }

    /**
     * 根据ID获取项目详情
     */
    @GetMapping("/{id}")
    public ApiResponse<ProjectVO> getProjectById(@PathVariable Long id) {
        log.info("查询项目详情，ID: {}", id);
        
        ProjectVO projectVO = projectService.getProjectVOById(id);
        return ResponseBuilder.success(projectVO);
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
        
        return ResponseBuilder.success(result);
    }

    /**
     * 更新项目
     */
    @PutMapping("/{id}")
    public ApiResponse<ProjectVO> updateProject(@PathVariable Long id, 
                                               @Valid @RequestBody ProjectUpdateRequest request) {
        log.info("更新项目，ID: {}, 请求: {}", id, request);
        
        Project project = new Project();
        BeanUtils.copyProperties(request, project);
        project.setId(id);
        
        ProjectVO result = projectService.updateProject(project);
        return ResponseBuilder.success(result);
    }

    /**
     * 逻辑删除项目
     */
    @DeleteMapping("/{id}")
    public ApiResponse<Void> deleteProject(@PathVariable Long id) {
        log.info("删除项目，ID: {}", id);
        
        boolean result = projectService.deleteProject(id);
        if (result) {
            return ResponseBuilder.success();
        } else {
            return ResponseBuilder.error(500, "删除项目失败");
        }
    }
}