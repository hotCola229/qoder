package com.example.backend.controller;

import com.example.backend.entity.ExternalCallLog;
import com.example.backend.mapper.ExternalCallLogMapper;
import com.example.backend.service.ExternalCallLogService;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.github.tomakehurst.wiremock.WireMockServer;
import com.github.tomakehurst.wiremock.client.WireMock;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.HttpStatus;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;

import java.util.List;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
class DictControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @Autowired
    private ExternalCallLogMapper externalCallLogMapper;

    @Autowired
    private ExternalCallLogService externalCallLogService;

    private WireMockServer wireMockServer;

    @BeforeEach
    void setUp() {
        // 启动WireMock服务器
        wireMockServer = new WireMockServer(com.github.tomakehurst.wiremock.core.WireMockConfiguration.options().port(18023));
        wireMockServer.start();
        WireMock.configureFor("localhost", 18023);

        // 清理日志表
        externalCallLogMapper.delete(null);
    }

    @AfterEach
    void tearDown() {
        if (wireMockServer != null && wireMockServer.isRunning()) {
            wireMockServer.stop();
        }
    }

    @Test
    void testDictQuery_Success() throws Exception {
        // 准备测试数据
        String dictType = "test-type";
        String traceId = UUID.randomUUID().toString();

        // Mock成功的第三方响应
        String responseBody = "{\n" +
                "  \"total\": 2,\n" +
                "  \"data\": [\n" +
                "    {\"code\": \"1\", \"value\": \"选项1\"},\n" +
                "    {\"code\": \"2\", \"value\": \"选项2\"}\n" +
                "  ],\n" +
                "  \"totalPage\": 1,\n" +
                "  \"currentPageNum\": 1,\n" +
                "  \"pageSize\": 10\n" +
                "}";

        wireMockServer.stubFor(WireMock.get(WireMock.urlPathEqualTo("/api/v1/dataapi/execute/dict/query"))
                .withQueryParam("pageNum", WireMock.equalTo("1"))
                .withQueryParam("pageSize", WireMock.equalTo("10"))
                .withQueryParam("dictType", WireMock.equalTo(dictType))
                .willReturn(WireMock.aResponse()
                        .withStatus(HttpStatus.OK.value())
                        .withHeader("Content-Type", "application/json")
                        .withBody(responseBody)));

        // 执行请求
        mockMvc.perform(get("/api/dict/query")
                .param("pageNum", "1")
                .param("pageSize", "10")
                .param("dictType", dictType)
                .header("X-Trace-Id", traceId))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(0))
                .andExpect(jsonPath("$.message").value("ok"))
                .andExpect(jsonPath("$.data.total").value(2));

        // 验证日志记录
        Thread.sleep(100); // 等待异步日志保存完成
        
        List<ExternalCallLog> logs = externalCallLogMapper.selectList(null);
        assertEquals(1, logs.size());
        
        ExternalCallLog log = logs.get(0);
        assertEquals(traceId, log.getTraceId());
        assertEquals("DICT_QUERY", log.getService());
        assertEquals(1, log.getAttempt());
        assertEquals(1, log.getSuccess());
        assertEquals(200, log.getHttpStatus());
        assertNull(log.getExceptionType());
        assertNull(log.getExceptionMessage());
    }

    @Test
    void testDictQuery_ParameterValidation() throws Exception {
        String traceId = UUID.randomUUID().toString();

        // 测试pageNum < 1的情况
        mockMvc.perform(get("/api/dict/query")
                .param("pageNum", "0")
                .param("pageSize", "10")
                .param("dictType", "test")
                .header("X-Trace-Id", traceId))
                .andExpect(status().isBadRequest());

        // 测试pageSize > 100的情况
        mockMvc.perform(get("/api/dict/query")
                .param("pageNum", "1")
                .param("pageSize", "101")
                .param("dictType", "test")
                .header("X-Trace-Id", traceId))
                .andExpect(status().isBadRequest());

        // 测试dictType为空的情况
        mockMvc.perform(get("/api/dict/query")
                .param("pageNum", "1")
                .param("pageSize", "10")
                .param("dictType", "")
                .header("X-Trace-Id", traceId))
                .andExpect(status().isBadRequest());

        // 验证没有产生日志记录
        Thread.sleep(100);
        List<ExternalCallLog> logs = externalCallLogMapper.selectList(null);
        assertEquals(0, logs.size());
    }
}