# Project管理功能验证命令

## 准备工作

首先确保MySQL服务运行，并执行数据库脚本：
```bash
mysql -u root -p < ./db.sql
```

启动Spring Boot应用：
```bash
cd backend
mvn spring-boot:run
```

## curl验证命令

### 1. 创建项目（成功）
```bash
curl -X POST http://localhost:8080/api/projects \
  -H "Content-Type: application/json" \
  -d '{
    "name": "我的第一个项目",
    "owner": "张三",
    "status": 1
  }'
```

**预期结果：**
```json
{
  "code": 0,
  "message": "ok",
  "data": {
    "id": 1,
    "name": "我的第一个项目",
    "owner": "张三",
    "status": 1,
    "createdAt": "2026-02-06T10:30:00",
    "updatedAt": "2026-02-06T10:30:00",
    "deleted": 0
  }
}
```

### 2. 创建项目（参数校验失败）
```bash
curl -X POST http://localhost:8080/api/projects \
  -H "Content-Type: application/json" \
  -d '{
    "name": "我的第一个项目",
    "owner": "张三",
    "status": 9
  }'
```

**预期结果：**
```json
{
  "code": 40001,
  "message": "项目状态只能是0、1、2"
}
```

### 3. 查询项目详情（成功）
```bash
curl -X GET http://localhost:8080/api/projects/1
```

**预期结果：**
```json
{
  "code": 0,
  "message": "ok",
  "data": {
    "id": 1,
    "name": "我的第一个项目",
    "owner": "张三",
    "status": 1,
    "createdAt": "2026-02-06T10:30:00",
    "updatedAt": "2026-02-06T10:30:00",
    "deleted": 0
  }
}
```

### 4. 查询项目详情（不存在）
```bash
curl -X GET http://localhost:8080/api/projects/999
```

**预期结果：**
```json
{
  "code": 40401,
  "message": "项目不存在"
}
```

### 5. 分页查询项目列表
```bash
curl -X GET "http://localhost:8080/api/projects?page=1&size=10&keyword=项目"
```

**预期结果：**
```json
{
  "code": 0,
  "message": "ok",
  "data": {
    "records": [
      {
        "id": 1,
        "name": "我的第一个项目",
        "owner": "张三",
        "status": 1,
        "createdAt": "2026-02-06T10:30:00",
        "updatedAt": "2026-02-06T10:30:00",
        "deleted": 0
      }
    ],
    "page": 1,
    "size": 10,
    "total": 1
  }
}
```

### 6. 更新项目（成功）
```bash
curl -X PUT http://localhost:8080/api/projects/1 \
  -H "Content-Type: application/json" \
  -d '{
    "name": "更新后的项目名称",
    "owner": "李四",
    "status": 2
  }'
```

**预期结果：**
```json
{
  "code": 0,
  "message": "ok",
  "data": {
    "id": 1,
    "name": "更新后的项目名称",
    "owner": "李四",
    "status": 2,
    "createdAt": "2026-02-06T10:30:00",
    "updatedAt": "2026-02-06T10:35:00",
    "deleted": 0
  }
}
```

### 7. 删除项目（逻辑删除）
```bash
curl -X DELETE http://localhost:8080/api/projects/1
```

**预期结果：**
```json
{
  "code": 0,
  "message": "ok"
}
```

### 8. 查询已删除项目（验证逻辑删除）
```bash
curl -X GET http://localhost:8080/api/projects/1
```

**预期结果：**
```json
{
  "code": 40401,
  "message": "项目不存在"
}
```

### 9. 创建多个项目用于分页测试
```bash
# 创建多个项目
for i in {1..15}; do
  curl -X POST http://localhost:8080/api/projects \
    -H "Content-Type: application/json" \
    -d "{
      \"name\": \"测试项目${i}\",
      \"owner\": \"用户${i}\",
      \"status\": $((i % 3))
    }"
done
```

### 10. 分页查询测试
```bash
# 第一页
curl -X GET "http://localhost:8080/api/projects?page=1&size=5"

# 第二页  
curl -X GET "http://localhost:8080/api/projects?page=2&size=5"

# 关键词搜索
curl -X GET "http://localhost:8080/api/projects?keyword=测试"
```

## 验证要点

1. ✅ 所有成功响应都返回 `{ "code": 0, "message": "ok", "data": ... }`
2. ✅ 参数校验失败返回 `code: 40001` 和中文错误信息
3. ✅ 项目不存在返回 `code: 40401` 和中文错误信息
4. ✅ 逻辑删除后无法再查询到该项目
5. ✅ 分页查询返回正确的 `records`, `page`, `size`, `total` 结构
6. ✅ `createdAt` 和 `updatedAt` 字段自动填充
7. ✅ 更新操作会更新 `updatedAt` 时间戳
8. ✅ 逻辑删除操作会更新 `deleted` 字段和 `updatedAt` 字段