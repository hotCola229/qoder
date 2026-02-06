# Spring Boot 项目

这是一个基于 Spring Boot 2.7.x 的多模块项目，使用 Java 8 和 Maven 构建。

## 项目结构

```
.
├── pom.xml
├── README.md
├── TASKS.md
└── backend
    ├── pom.xml
    └── src
        ├── main
        │   ├── java/com/example/backend/BackendApplication.java
        │   ├── java/com/example/backend/controller/HealthController.java
        │   └── resources/application.yml
        └── test
            └── java/com/example/backend/controller/HealthControllerTest.java
```

## 构建与测试

### 构建项目

```bash
mvn clean compile
```

**期望结果**：项目成功编译，无错误信息

### 运行测试

```bash
mvn test
```

**期望结果**：所有测试通过，显示类似以下输出：
```
[INFO] Tests run: 1, Failures: 0, Errors: 0, Skipped: 0
[INFO] BUILD SUCCESS
```

## 启动应用

### 方式一：使用 Maven 插件

```bash
mvn -pl backend spring-boot:run
```

### 方式二：打包后运行

```bash
# 先打包
mvn clean package

# 运行 jar 包
java -jar backend/target/backend-1.0.0.jar
```

**期望结果**：应用成功启动，控制台显示类似以下信息：
```
Tomcat started on port(s): 8080 (http)
Started BackendApplication in X.XXX seconds
```

## 验证 Health 接口

应用启动后，可以通过以下方式验证健康检查接口：

### 1. 自定义 health 接口

```bash
curl http://localhost:8080/health
```

**期望结果**：
```json
{"status":"UP"}
```

### 2. Spring Boot Actuator health 接口

```bash
curl http://localhost:8080/actuator/health
```

**期望结果**：
```json
{"status":"UP"}
```

## 技术栈

- Java 8
- Spring Boot 2.7.18
- Maven 3.x
- Spring Boot Actuator
- JUnit 5 (测试框架)

## 依赖说明

- `spring-boot-starter-web`：Web 应用基础依赖
- `spring-boot-starter-actuator`：应用监控和健康检查
- `spring-boot-starter-test`：测试依赖（JUnit 5, Mockito 等）