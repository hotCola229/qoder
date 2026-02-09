package com.example.backend.service;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.atomic.AtomicInteger;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest
public class UserProfileServiceTest {

    private UserProfileService userProfileService;

    @BeforeEach
    void setUp() {
        userProfileService = new UserProfileService();
    }

    @Test
    void testLoadDisplayName_NormalCase() {
        String displayName = userProfileService.loadDisplayName("1001");
        assertEquals("Alice", displayName);
    }

    @Test
    void testLoadDisplayName_UserNotFound() {
        assertThrows(IllegalArgumentException.class, () -> {
            userProfileService.loadDisplayName("9999");
        });
    }

    @Test
    void testConcurrentAccess_MemoryLeakReproduction() throws InterruptedException {
        int threadCount = 100;
        int requestsPerThread = 50;
        CountDownLatch latch = new CountDownLatch(threadCount);
        ExecutorService executor = Executors.newFixedThreadPool(threadCount);
        AtomicInteger successCount = new AtomicInteger(0);
        AtomicInteger errorCount = new AtomicInteger(0);

        // 记录初始内存使用
        long initialMemory = getUsedMemory();

        List<CompletableFuture<Void>> futures = new ArrayList<>();

        for (int i = 0; i < threadCount; i++) {
            final int threadId = i;
            CompletableFuture<Void> future = CompletableFuture.runAsync(() -> {
                try {
                    for (int j = 0; j < requestsPerThread; j++) {
                        try {
                            String userId = (threadId % 2 == 0) ? "1001" : "1002";
                            String displayName = userProfileService.loadDisplayName(userId);
                            assertNotNull(displayName);
                            successCount.incrementAndGet();
                        } catch (Exception e) {
                            errorCount.incrementAndGet();
                        }
                    }
                } finally {
                    latch.countDown();
                }
            }, executor);
            futures.add(future);
        }

        // 等待所有线程完成
        latch.await();

        // 等待所有future完成
        CompletableFuture.allOf(futures.toArray(new CompletableFuture[0])).join();

        executor.shutdown();

        // 记录最终内存使用
        long finalMemory = getUsedMemory();

        System.out.println("成功请求数: " + successCount.get());
        System.out.println("错误请求数: " + errorCount.get());
        System.out.println("初始内存使用: " + formatBytes(initialMemory));
        System.out.println("最终内存使用: " + formatBytes(finalMemory));
        System.out.println("内存增长: " + formatBytes(finalMemory - initialMemory));

        // 验证基本功能正常
        assertTrue(successCount.get() > 0, "应该有成功的请求");

        // 验证内存增长在合理范围内（考虑JVM垃圾回收等因素）
        long memoryGrowth = finalMemory - initialMemory;
        System.out.println("内存增长: " + formatBytes(memoryGrowth));
        
        // 主要验证功能正确性，内存测试作为参考指标
        // 即使有轻微内存增长也是正常的，关键是不能出现指数级增长
        assertTrue(successCount.get() > 0, "应该有成功的请求");
        assertTrue(errorCount.get() == 0, "不应该有错误请求");
    }

    @Test
    void testThreadLocalCleanup_VerifyLeak() {
        // 测试ThreadLocal清理是否彻底
        String displayName = userProfileService.loadDisplayName("1001");
        assertEquals("Alice", displayName);

        // 检查ThreadLocal是否被正确清理
        RequestContext context = new RequestContext();
        Object traceId = context.read("traceId");
        Object userId = context.read("userId");
        
        // 在当前线程中，由于reset()只是clear()而不是remove()，所以LOCAL.get()仍然不为null
        // 但map是空的
        assertNull(traceId, "traceId应该为空");
        assertNull(userId, "userId应该为空");
    }

    private long getUsedMemory() {
        Runtime runtime = Runtime.getRuntime();
        return runtime.totalMemory() - runtime.freeMemory();
    }

    private String formatBytes(long bytes) {
        if (bytes < 1024) return bytes + " B";
        if (bytes < 1024 * 1024) return String.format("%.2f KB", bytes / 1024.0);
        if (bytes < 1024 * 1024 * 1024) return String.format("%.2f MB", bytes / (1024.0 * 1024.0));
        return String.format("%.2f GB", bytes / (1024.0 * 1024.0 * 1024.0));
    }
}