package com.example.backend.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.example.backend.entity.Project;
import com.example.backend.mapper.ProjectMapper;
import com.example.backend.service.ProjectService;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

/**
 * 项目服务实现类
 */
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
}