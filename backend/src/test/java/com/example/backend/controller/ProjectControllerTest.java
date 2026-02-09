package com.example.backend.controller;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.example.backend.dto.ApiResponse;
import com.example.backend.entity.Project;
import com.example.backend.mapper.ProjectMapper;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.UUID;

import static org.hamcrest.Matchers.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
@Transactional  // 测试完成后回滚事务
public class ProjectControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @Autowired
    private ProjectMapper projectMapper;

    @BeforeEach
    void setUp() {
        // 清理测试数据
        projectMapper.delete(new QueryWrapper<>());
    }

    @Test
    void testCreateProject_Success() throws Exception {
        // 准备测试数据
        String projectName = "测试项目_" + UUID.randomUUID().toString().substring(0, 8);
        
        String requestBody = "{\n" +
                "  \"name\": \"" + projectName + "\",\n" +
                "  \"owner\": \"张三\",\n" +
                "  \"status\": 1\n" +
                "}";

        // 执行测试
        mockMvc.perform(post("/api/projects")
                .contentType(MediaType.APPLICATION_JSON)
                .content(requestBody))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(0))
                .andExpect(jsonPath("$.message").value("ok"))
                .andExpect(jsonPath("$.data.name").value(projectName))
                .andExpect(jsonPath("$.data.owner").value("张三"))
                .andExpect(jsonPath("$.data.status").value(1))
                .andExpect(jsonPath("$.data.id").exists())
                .andExpect(jsonPath("$.data.createdAt").exists())
                .andExpect(jsonPath("$.data.updatedAt").exists());
    }

    @Test
    void testCreateProject_ValidationError() throws Exception {
        // 准备无效数据（status超出范围）
        String requestBody = "{\n" +
                "  \"name\": \"测试项目\",\n" +
                "  \"owner\": \"张三\",\n" +
                "  \"status\": 9\n" +
                "}";

        // 执行测试
        mockMvc.perform(post("/api/projects")
                .contentType(MediaType.APPLICATION_JSON)
                .content(requestBody))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.code").value(40001))
                .andExpect(jsonPath("$.message").value(containsString("项目状态只能是0、1、2")));
    }

    @Test
    void testGetProjectById_NotFound() throws Exception {
        // 查询不存在的项目
        mockMvc.perform(get("/api/projects/999999"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.code").value(40401))
                .andExpect(jsonPath("$.message").value("项目不存在或已被删除，ID: 999999"));
    }

    @Test
    void testGetProjectById_LogicalDeleted() throws Exception {
        // 创建一个项目然后逻辑删除
        Project project = new Project();
        project.setName("待删除项目");
        project.setOwner("李四");
        project.setStatus(1);
        project.setCreatedAt(LocalDateTime.now());
        project.setUpdatedAt(LocalDateTime.now());
        project.setDeleted(0);
        projectMapper.insert(project);

        // 直接更新deleted字段模拟逻辑删除
        Project toDelete = new Project();
        toDelete.setId(project.getId());
        toDelete.setDeleted(1);
        projectMapper.updateById(toDelete);

        // 尝试查询已删除的项目
        mockMvc.perform(get("/api/projects/" + project.getId()))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.code").value(40401))
                .andExpect(jsonPath("$.message").value("项目不存在或已被删除，ID: " + project.getId()));
    }

    @Test
    void testListProjects_Pagination() throws Exception {
        // 准备测试数据
        for (int i = 1; i <= 5; i++) {
            Project project = new Project();
            project.setName("分页测试项目" + i);
            project.setOwner("用户" + i);
            project.setStatus(i % 3); // 循环设置状态0,1,2
            project.setCreatedAt(LocalDateTime.now().minusDays(i));
            project.setUpdatedAt(LocalDateTime.now().minusDays(i));
            project.setDeleted(0);
            projectMapper.insert(project);
        }

        // 测试分页查询
        mockMvc.perform(get("/api/projects")
                .param("page", "1")
                .param("size", "3"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(0))
                .andExpect(jsonPath("$.data.records").isArray())
                .andExpect(jsonPath("$.data.records.length()").value(greaterThanOrEqualTo(3)))
                .andExpect(jsonPath("$.data.current").value(1))
                .andExpect(jsonPath("$.data.size").value(3))
                .andExpect(jsonPath("$.data.total").value(greaterThanOrEqualTo(1)));
    }

    @Test
    void testListProjects_KeywordSearch() throws Exception {
        // 准备测试数据
        Project project1 = new Project();
        project1.setName("Java开发项目");
        project1.setOwner("王五");
        project1.setStatus(1);
        project1.setCreatedAt(LocalDateTime.now());
        project1.setUpdatedAt(LocalDateTime.now());
        project1.setDeleted(0);
        projectMapper.insert(project1);

        Project project2 = new Project();
        project2.setName("Python数据分析");
        project2.setOwner("Java开发者");
        project2.setStatus(0);
        project2.setCreatedAt(LocalDateTime.now());
        project2.setUpdatedAt(LocalDateTime.now());
        project2.setDeleted(0);
        projectMapper.insert(project2);

        // 测试关键词搜索（应该匹配两个项目，因为一个name包含Java，一个owner包含Java）
        mockMvc.perform(get("/api/projects")
                .param("keyword", "Java"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(0))
                .andExpect(jsonPath("$.data.records.length()").value(2));
    }

    @Test
    void testUpdateProject_Success() throws Exception {
        // 先创建一个项目
        Project project = new Project();
        project.setName("原始项目");
        project.setOwner("原始负责人");
        project.setStatus(0);
        project.setCreatedAt(LocalDateTime.now());
        project.setUpdatedAt(LocalDateTime.now());
        project.setDeleted(0);
        projectMapper.insert(project);

        // 准备更新数据
        String updateRequestBody = "{\n" +
                "  \"name\": \"更新后的项目\",\n" +
                "  \"owner\": \"新负责人\",\n" +
                "  \"status\": 1\n" +
                "}";

        // 执行更新
        mockMvc.perform(put("/api/projects/" + project.getId())
                .contentType(MediaType.APPLICATION_JSON)
                .content(updateRequestBody))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(0))
                .andExpect(jsonPath("$.data.name").value("更新后的项目"))
                .andExpect(jsonPath("$.data.owner").value("新负责人"))
                .andExpect(jsonPath("$.data.status").value(1))
                .andExpect(jsonPath("$.data.id").value(project.getId()))
                .andExpect(jsonPath("$.data.createdAt").exists())
                .andExpect(jsonPath("$.data.updatedAt").exists());

        // 验证更新时间被自动更新
        Thread.sleep(1000); // 等待1秒确保时间戳不同
        Project updatedProject = projectMapper.selectById(project.getId());
        org.assertj.core.api.Assertions.assertThat(updatedProject.getUpdatedAt()).isAfter(project.getUpdatedAt());
    }

    @Test
    void testDeleteProject_Success() throws Exception {
        // 先创建一个项目
        Project project = new Project();
        project.setName("待删除项目");
        project.setOwner("删除测试");
        project.setStatus(1);
        project.setCreatedAt(LocalDateTime.now());
        project.setUpdatedAt(LocalDateTime.now());
        project.setDeleted(0);
        projectMapper.insert(project);

        // 执行删除
        mockMvc.perform(delete("/api/projects/" + project.getId()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(0));

        // 验证项目已被逻辑删除
        Project deletedProject = projectMapper.selectById(project.getId());
        org.assertj.core.api.Assertions.assertThat(deletedProject).isNotNull();
        org.assertj.core.api.Assertions.assertThat(deletedProject.getId()).isEqualTo(project.getId());
        org.assertj.core.api.Assertions.assertThat(deletedProject.getDeleted()).isEqualTo(1);
    }
}