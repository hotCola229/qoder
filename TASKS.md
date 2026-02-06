# 项目待办清单

## 基础环境搭建
- [x] 创建根目录的pom.xml文件（Maven多模块配置）
- [x] 创建backend模块目录结构
- [x] 创建backend模块的pom.xml文件

## 核心代码开发
- [x] 创建BackendApplication启动类
- [x] 创建HealthController控制器
- [x] 创建application.yml配置文件
- [x] 创建HealthControllerTest测试类

## 文档编写
- [x] 创建README.md文档
- [x] 创建TASKS.md待办清单

## 验证测试
- [ ] 执行mvn test验证测试通过
- [ ] 启动应用并验证health接口

## 验证命令参考

### 构建和测试
```bash
# 清理并编译项目
mvn clean compile

# 运行测试
mvn test

# 打包项目
mvn clean package
```

### 启动应用
```bash
# 方式一：使用Maven插件启动
mvn -pl backend spring-boot:run

# 方式二：运行打包后的jar文件
java -jar backend/target/backend-1.0.0.jar
```

### 验证接口
```bash
# 验证自定义health接口
curl http://localhost:8080/health

# 验证Actuator health接口
curl http://localhost:8080/actuator/health
```