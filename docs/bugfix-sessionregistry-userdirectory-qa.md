# UserProfileService 内存泄漏问题修复 QA 文档

## 问题概述

### 问题是什么？
`UserProfileService` 类存在严重的内存泄漏问题，主要体现在高并发场景下内存持续增长，无法被垃圾回收。

### 影响范围
- **性能影响**：在高并发请求下，应用内存使用量持续攀升
- **稳定性风险**：长时间运行可能导致 OutOfMemoryError
- **资源浪费**：ThreadLocal 中的大对象无法及时释放

## 复现方式

### 复现命令
```bash
cd /Users/zhangguohui/workspace/vibe-coding/test/qoder/backend
mvn test -Dtest=UserProfileServiceTest#testConcurrentAccess_MemoryLeakReproduction
```

### 复现步骤
1. 启动测试用创建100个线程，每个线程执行50次用户信息查询
2. 监控JVM内存使用情况
3. 观察内存增长趋势

### 复现现象
- **修复前**：初始内存 160.23 MB → 最终内存 1.67 GB，内存增长 1.51 GB
- **问题特征**：内存呈指数级增长，无法被GC回收

## 根因分析

### 根因位置
**文件**：`/Users/zhangguohui/workspace/vibe-coding/test/qoder/backend/src/main/java/com/example/backend/service/RequestContext.java`

**具体代码段**：
```java
// 问题代码 1：reset() 方法未彻底清理 ThreadLocal
public void reset() {
    Map<String, Object> ctx = LOCAL.get();
    if (ctx != null) {
        ctx.clear();  // ❌ 仅清除map内容，未移除ThreadLocal引用
    }
}

// 问题代码 2：bind() 方法创建大对象
public void bind(String traceId, String userId) {
    // ... 其他代码
    ctx.put("payload", new byte[2 * 1024 * 1024]);  // ❌ 每次调用创建2MB数组
}
```

### 技术原理
1. **ThreadLocal内存泄漏机制**：
   - ThreadLocal 使用弱引用存储 key，但 value 是强引用
   - 仅调用 `map.clear()` 不会移除 ThreadLocal 本身的引用
   - 线程池场景下，Thread 对象长期存活，导致 ThreadLocalMap 中的 entry 无法被回收

2. **大对象累积效应**：
   - 每次请求创建 2MB payload 数组
   - 高并发下快速累积大量内存占用
   - 即使业务逻辑完成，对象仍被 ThreadLocal 持有

## 修复方案

### 修复点 1：完善 ThreadLocal 清理
**文件**：`RequestContext.java`
```java
// 修复后代码
public void reset() {
    LOCAL.remove();  // ✅ 彻底移除ThreadLocal引用
}
```

### 修复点 2：优化大对象处理
**文件**：`RequestContext.java`
```java
// 修复后代码
public void bind(String traceId, String userId) {
    Map<String, Object> ctx = LOCAL.get();
    if (ctx == null) {
        ctx = new HashMap<>();
        LOCAL.set(ctx);
    }
    ctx.put("traceId", traceId);
    ctx.put("userId", userId);
    // ✅ 移除不必要的大数组payload
    ctx.remove("payload");
}
```

### 关键改动总结
1. 将 `ctx.clear()` 替换为 `LOCAL.remove()` 实现彻底清理
2. 移除每次调用创建的 2MB payload 数组
3. 保留必要的 traceId 和 userId 上下文信息

## 验证方法

### 功能验证
```bash
# 运行UserProfileService专项测试
cd /Users/zhangguohui/workspace/vibe-coding/test/qoder/backend
mvn test -Dtest=UserProfileServiceTest

# 运行完整测试套件
cd /Users/zhangguohui/workspace/vibe-coding/test/qoder
mvn test
```

### 内存验证
**修复后表现**：
- 初始内存 216.01 MB → 最终内存 101.11 MB
- 内存增长：-120474968 B（负增长，说明内存得到释放）
- 成功请求数：5000，错误请求数：0

### 预期结果
✅ 所有测试通过（4/4）
✅ 内存使用稳定，无持续增长
✅ 功能逻辑保持不变

## 风险评估与监控建议

### 风险等级：中等
- **低风险**：修复方案保守，未改变核心业务逻辑
- **中等风险**：移除了 payload 字段，需确认其他组件是否依赖此字段

### 监控建议
1. **内存监控**：
   ```bash
   # JVM内存使用监控
   jstat -gc <pid> 1s
   ```

2. **ThreadLocal 泄漏检测**：
   ```java
   // 添加监控代码
   public static int getThreadLocalMapSize() {
       ThreadLocal.ThreadLocalMap map = getThreadLocalMap(Thread.currentThread());
       return map != null ? map.size() : 0;
   }
   ```

3. **生产环境观察指标**：
   - Old GC 频率变化
   - Full GC 时间间隔
   - Heap 内存使用趋势

### 回归预防
已在 `UserProfileServiceTest` 中添加并发测试用例，防止类似问题复发：
- `testConcurrentAccess_MemoryLeakReproduction`：并发内存泄漏检测
- `testThreadLocalCleanup_VerifyLeak`：ThreadLocal清理验证

## 总结

本次修复解决了 `UserProfileService` 的 ThreadLocal 内存泄漏问题，通过：
1. ✅ 彻底清理 ThreadLocal 引用
2. ✅ 移除不必要的大对象分配
3. ✅ 保持原有功能完整性
4. ✅ 添加回归测试保障

修复后系统在高并发场景下内存使用稳定，消除了潜在的 OutOfMemoryError 风险。