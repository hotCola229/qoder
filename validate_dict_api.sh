#!/bin/bash

# 字典查询接口验证脚本

echo "=== 字典查询接口验证 ==="

# 启动应用
echo "启动Spring Boot应用..."
cd /Users/zhangguohui/workspace/vibe-coding/test/qoder
mvn -pl backend spring-boot:run &
APP_PID=$!

# 等待应用启动
echo "等待应用启动..."
sleep 15

# 测试1: 正常查询
echo ""
echo "--- 测试1: 正常字典查询 ---"
curl -v -X GET "http://localhost:8080/api/dict/query?pageNum=1&pageSize=10&dictType=test" \
  -H "X-Trace-Id: test-trace-id-001" \
  -H "Accept: application/json"

# 测试2: 参数验证 - pageNum < 1
echo ""
echo "--- 测试2: 参数验证 - pageNum < 1 ---"
curl -v -X GET "http://localhost:8080/api/dict/query?pageNum=0&pageSize=10&dictType=test" \
  -H "Accept: application/json"

# 测试3: 参数验证 - pageSize > 100
echo ""
echo "--- 测试3: 参数验证 - pageSize > 100 ---"
curl -v -X GET "http://localhost:8080/api/dict/query?pageNum=1&pageSize=101&dictType=test" \
  -H "Accept: application/json"

# 测试4: 参数验证 - dictType为空
echo ""
echo "--- 测试4: 参数验证 - dictType为空 ---"
curl -v -X GET "http://localhost:8080/api/dict/query?pageNum=1&pageSize=10&dictType=" \
  -H "Accept: application/json"

# 测试5: 不带traceId的请求
echo ""
echo "--- 测试5: 不带traceId的请求 ---"
curl -v -X GET "http://localhost:8080/api/dict/query?pageNum=1&pageSize=10&dictType=test-no-trace" \
  -H "Accept: application/json"

echo ""
echo "=== 验证完成 ==="

# 停止应用
echo "停止应用..."
kill $APP_PID