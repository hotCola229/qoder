package com.example.backend.config;

import io.github.bucket4j.Bandwidth;
import io.github.bucket4j.Bucket;
import io.github.bucket4j.Refill;
import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.client.HttpComponentsClientHttpRequestFactory;
import org.springframework.retry.backoff.ExponentialBackOffPolicy;
import org.springframework.retry.policy.SimpleRetryPolicy;
import org.springframework.retry.support.RetryTemplate;
import org.springframework.web.client.RestTemplate;

import java.time.Duration;
import java.util.concurrent.TimeUnit;

/**
 * 字典查询配置类
 */
@Configuration
@ConfigurationProperties(prefix = "dict-query")
@Data
public class DictQueryConfig {

    private ThirdParty thirdParty = new ThirdParty();
    private Http http = new Http();
    private Retry retry = new Retry();
    private RateLimit rateLimit = new RateLimit();

    @Data
    public static class ThirdParty {
        private String baseUrl;
        private String appKey;
        private String appSecret;
    }

    @Data
    public static class Http {
        private int connectTimeout = 5000;
        private int readTimeout = 10000;
    }

    @Data
    public static class Retry {
        private int maxAttempts = 3;
        private long initialDelay = 1000;
        private double multiplier = 2.0;
        private long maxDelay = 10000;
    }

    @Data
    public static class RateLimit {
        private int capacity = 10;
        private int refillTokens = 10;
        private int refillDuration = 60;
        private TimeUnit timeUnit = TimeUnit.SECONDS;
    }

    /**
     * 配置RestTemplate
     */
    @Bean
    public RestTemplate restTemplate() {
        HttpComponentsClientHttpRequestFactory factory = new HttpComponentsClientHttpRequestFactory();
        factory.setConnectTimeout(http.getConnectTimeout());
        factory.setReadTimeout(http.getReadTimeout());
        return new RestTemplate(factory);
    }

    /**
     * 配置重试模板
     */
    @Bean
    public RetryTemplate retryTemplate() {
        RetryTemplate retryTemplate = new RetryTemplate();

        // 设置重试策略
        SimpleRetryPolicy retryPolicy = new SimpleRetryPolicy();
        retryPolicy.setMaxAttempts(retry.getMaxAttempts());
        retryTemplate.setRetryPolicy(retryPolicy);

        // 设置退避策略（指数退避）
        ExponentialBackOffPolicy backOffPolicy = new ExponentialBackOffPolicy();
        backOffPolicy.setInitialInterval(retry.getInitialDelay());
        backOffPolicy.setMultiplier(retry.getMultiplier());
        backOffPolicy.setMaxInterval(retry.getMaxDelay());
        retryTemplate.setBackOffPolicy(backOffPolicy);

        return retryTemplate;
    }

    /**
     * 配置限流桶
     */
    @Bean
    public Bucket rateLimitBucket() {
        Refill refill = Refill.intervally(rateLimit.getRefillTokens(), 
                                        Duration.ofSeconds(rateLimit.getRefillDuration()));
        Bandwidth limit = Bandwidth.classic(rateLimit.getCapacity(), refill);
        return Bucket.builder()
                .addLimit(limit)
                .build();
    }
}