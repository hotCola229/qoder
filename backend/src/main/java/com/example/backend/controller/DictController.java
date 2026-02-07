package com.example.backend.controller;

import com.example.backend.dto.ApiResponse;
import com.example.backend.dto.DictQueryRequest;
import com.example.backend.service.ThirdPartyDictService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import javax.servlet.http.HttpServletRequest;
import javax.validation.Valid;
import javax.validation.constraints.Max;
import javax.validation.constraints.Min;
import javax.validation.constraints.NotBlank;
import javax.validation.constraints.Size;
import java.util.UUID;

/**
 * 字典查询控制器
 */
@Slf4j
@RestController
@RequestMapping("/api/dict")
@RequiredArgsConstructor
@Validated
public class DictController {

    private final ThirdPartyDictService thirdPartyDictService;

    /**
     * 字典查询接口
     * 
     * @param pageNum  页码，从1开始
     * @param pageSize 页面大小，1-100之间
     * @param dictType 字典类型，非空，长度不超过50
     * @param request  HTTP请求对象，用于获取traceId
     * @return 第三方接口响应数据
     */
    @GetMapping("/query")
    public ApiResponse<Object> queryDict(
            @RequestParam @Min(value = 1, message = "pageNum必须大于等于1") Integer pageNum,
            @RequestParam @Min(value = 1, message = "pageSize必须大于等于1") 
                         @Max(value = 100, message = "pageSize必须小于等于100") Integer pageSize,
            @RequestParam @NotBlank(message = "dictType不能为空") 
                         @Size(max = 50, message = "dictType长度不能超过50") String dictType,
            HttpServletRequest request) {
        
        log.info("收到字典查询请求: pageNum={}, pageSize={}, dictType={}", pageNum, pageSize, dictType);
        
        // 获取或生成traceId
        String traceId = request.getHeader("X-Trace-Id");
        if (StringUtils.isBlank(traceId)) {
            traceId = UUID.randomUUID().toString();
            log.debug("生成新的traceId: {}", traceId);
        }
        
        try {
            // 调用第三方服务
            Object result = thirdPartyDictService.queryDict(pageNum, pageSize, dictType, traceId);
            
            log.info("字典查询成功: traceId={}", traceId);
            return ApiResponse.success(result);
            
        } catch (Exception e) {
            log.error("字典查询失败: traceId={}, error={}", traceId, e.getMessage(), e);
            throw e;
        }
    }

    /**
     * DTO方式的字典查询接口（备用方案）
     * 
     * @param request 请求DTO
     * @param httpRequest HTTP请求对象
     * @return 第三方接口响应数据
     */
    @GetMapping("/query-dto")
    public ApiResponse<Object> queryDictDto(@Valid DictQueryRequest request, 
                                          HttpServletRequest httpRequest) {
        return queryDict(request.getPageNum(), request.getPageSize(), 
                        request.getDictType(), httpRequest);
    }
}