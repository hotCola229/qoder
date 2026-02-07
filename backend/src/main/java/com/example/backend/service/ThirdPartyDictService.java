package com.example.backend.service;

import com.example.backend.config.DictQueryConfig;
import com.example.backend.entity.ExternalCallLog;
import com.example.backend.exception.BusinessException;
import com.example.backend.exception.ErrorCode;
import com.example.backend.util.ThirdPartySignatureUtil;
import io.github.bucket4j.Bucket;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpMethod;
import org.springframework.http.ResponseEntity;
import org.springframework.retry.RetryCallback;
import org.springframework.retry.RetryContext;
import org.springframework.retry.support.RetryTemplate;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestClientException;
import org.springframework.web.client.RestTemplate;
import org.springframework.web.util.UriComponentsBuilder;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

/**
 * 第三方字典查询服务
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class ThirdPartyDictService {

    private final DictQueryConfig dictQueryConfig;
    private final RestTemplate restTemplate;
    private final RetryTemplate retryTemplate;
    private final Bucket rateLimitBucket;
    private final ExternalCallLogService externalCallLogService;

    /**
     * 调用第三方字典查询接口
     *
     * @param pageNum   页码
     * @param pageSize  页面大小
     * @param dictType  字典类型
     * @param traceId   追踪ID
     * @return 第三方接口响应
     */
    public Object queryDict(int pageNum, int pageSize, String dictType, String traceId) {
        // 限流检查
        if (!rateLimitBucket.tryConsume(1)) {
            log.warn("第三方调用被限流: traceId={}", traceId);
            // 记录限流日志
            ExternalCallLog logEntry = createBaseLog(traceId, "DICT_QUERY");
            logEntry.setSuccess(0);
            logEntry.setAttempt(1);
            logEntry.setExceptionType("RATE_LIMIT");
            logEntry.setExceptionMessage("请求频率超出限制");
            externalCallLogService.saveLogAsync(logEntry);
            
            throw new BusinessException(ErrorCode.INTERNAL_ERROR, "请求频率超出限制，请稍后重试");
        }

        String url = dictQueryConfig.getThirdParty().getBaseUrl() + "api/v1/dataapi/execute/dict/query";
        
        // 构造查询参数
        Map<String, Object> queryParams = new HashMap<>();
        queryParams.put("pageNum", String.valueOf(pageNum));
        queryParams.put("pageSize", String.valueOf(pageSize));
        queryParams.put("dictType", dictType);

        try {
            return retryTemplate.execute((RetryCallback<Object, Exception>) context -> {
                int attempt = context.getRetryCount() + 1;
                log.info("调用第三方字典查询接口，尝试次数: {}, traceId: {}", attempt, traceId);
                
                long startTime = System.currentTimeMillis();
                
                try {
                    // 生成签名
                    String timestamp = ThirdPartySignatureUtil.generateTimestamp();
                    String signature = ThirdPartySignatureUtil.generateSignature(
                            "GET", "/api/v1/dataapi/execute/dict/query", queryParams,
                            dictQueryConfig.getThirdParty().getAppKey(),
                            dictQueryConfig.getThirdParty().getAppSecret(),
                            timestamp);

                    // 构造请求URL
                    UriComponentsBuilder uriBuilder = UriComponentsBuilder.fromHttpUrl(url);
                    queryParams.forEach(uriBuilder::queryParam);
                    String fullUrl = uriBuilder.toUriString();

                    // 设置请求头
                    HttpHeaders headers = new HttpHeaders();
                    headers.set("AppKey", dictQueryConfig.getThirdParty().getAppKey());
                    headers.set("Signature", signature);
                    headers.set("Timestamp", timestamp);

                    HttpEntity<?> entity = new HttpEntity<>(headers);

                    // 发送请求
                    ResponseEntity<Object> response = restTemplate.exchange(
                            fullUrl, HttpMethod.GET, entity, Object.class);

                    long duration = System.currentTimeMillis() - startTime;
                    
                    // 记录成功日志
                    ExternalCallLog logEntry = createBaseLog(traceId, "DICT_QUERY");
                    logEntry.setTargetUrl(fullUrl);
                    logEntry.setHttpMethod("GET");
                    logEntry.setQueryString(queryParams.toString());
                    logEntry.setHttpStatus(response.getStatusCodeValue());
                    logEntry.setSuccess(1);
                    logEntry.setAttempt(attempt);
                    logEntry.setDurationMs(duration);
                    externalCallLogService.saveLogAsync(logEntry);

                    log.info("第三方调用成功: traceId={}, attempt={}, status={}, duration={}ms", 
                            traceId, attempt, response.getStatusCodeValue(), duration);
                    
                    return response.getBody();
                    
                } catch (Exception e) {
                    long duration = System.currentTimeMillis() - startTime;
                    
                    // 记录失败日志
                    ExternalCallLog logEntry = createBaseLog(traceId, "DICT_QUERY");
                    logEntry.setTargetUrl(url);
                    logEntry.setHttpMethod("GET");
                    logEntry.setQueryString(queryParams.toString());
                    logEntry.setSuccess(0);
                    logEntry.setAttempt(attempt);
                    logEntry.setDurationMs(duration);
                    logEntry.setExceptionType(e.getClass().getSimpleName());
                    logEntry.setExceptionMessage(e.getMessage());
                    
                    // 设置HTTP状态码（如果是RestClientException）
                    if (e instanceof RestClientException) {
                        logEntry.setHttpStatus(500); // 默认500，实际可以根据具体情况调整
                    }
                    
                    externalCallLogService.saveLogAsync(logEntry);

                    log.error("第三方调用失败: traceId={}, attempt={}, duration={}ms", 
                             traceId, attempt, duration, e);
                    
                    throw e;
                }
            });
        } catch (Exception e) {
            log.error("第三方调用最终失败: traceId={}", traceId, e);
            throw new BusinessException(ErrorCode.INTERNAL_ERROR, "调用第三方服务失败: " + e.getMessage());
        }
    }

    /**
     * 创建基础日志实体
     */
    private ExternalCallLog createBaseLog(String traceId, String service) {
        ExternalCallLog logEntry = new ExternalCallLog();
        logEntry.setTraceId(StringUtils.isNotBlank(traceId) ? traceId : UUID.randomUUID().toString());
        logEntry.setService(service);
        return logEntry;
    }
}