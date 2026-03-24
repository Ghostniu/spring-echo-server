# Spring Echo Server

一个基于 Spring Boot 的 Echo 服务，用于回显 HTTP 请求的详细信息。

## 项目简介

本项目提供了一个简单的 HTTP Echo 服务，可以接收 GET、POST、PUT、DELETE 等 HTTP 请求，并以 JSON 格式返回请求的详细信息，包括请求方法、URL、请求头、请求参数、请求体等。

## 技术栈

- Java 1.8
- Spring Boot 2.7.18
- Maven

## 功能特性

- 支持 GET、POST、PUT、DELETE HTTP 方法
- 返回完整的请求信息：
  - HTTP 方法
  - 请求 URL
  - 请求路径
  - 路径变量
  - 查询参数
  - 请求头
  - 请求体（POST/PUT）
  - **请求处理耗时**
- 支持路径参数（例如：`/api/echo/{path}`）
- UTF-8 编码支持
- 内置健康检查端点
- 性能监控（自动计算并返回请求处理时间）

## 快速开始

### 环境要求

- JDK 1.8+
- Maven 3.6+

### 安装和运行

1. 克隆或下载项目

2. 编译项目：
```bash
mvn clean package
```

3. 运行项目：
```bash
mvn spring-boot:run
```

或者运行编译好的 jar 包：
```bash
java -jar target/spring-echo-server-1.0.0.jar
```

4. 服务启动后，访问 `http://localhost:8080/api/echo` 测试

## 构建镜像
docker build -f Dockerfile-build -t spring-echo-server:v0.02 --platform linux/amd64 . 

docker build -t spring-echo-server:v0.02 .

## 运行容器（一次性执行）
docker run --rm spring-echo-server:v0.02

## 或者在后台运行
docker run -d --name gc-alert-container spring-echo-server:v0.02

## 查看日志
docker logs gc-alert-container

docker tag spring-echo-server:v0.02 cowell-images.tencentcloudcr.com/cowellpi/spring-echo-server:v0.02
docker push cowell-images.tencentcloudcr.com/cowellpi/spring-echo-server:v0.02


## API 使用说明

### 基础端点

所有端点都位于 `/api/echo` 路径下。

### GET 请求

**不带路径参数：**
```bash
curl "http://localhost:8080/api/echo?name=test&value=123"
```

**带路径参数：**
```bash
curl "http://localhost:8080/api/echo/my-path?param=value"
```

**响应示例：**
```json
{
  "method": "GET",
  "url": "http://localhost:8080/api/echo",
  "uri": "/api/echo",
  "queryString": "name=test&value=123",
  "parameters": {
    "name": ["test"],
    "value": ["123"]
  },
  "headers": {
    "host": "localhost:8080",
    "user-agent": "curl/7.64.1",
    "accept": "*/*"
  },
  "duration": "15ms"
}
```

### POST 请求

```bash
curl -X POST "http://localhost:8080/api/echo" \
  -H "Content-Type: application/json" \
  -d '{"message":"Hello World","id":123}'
```

**响应示例：**
```json
{
  "method": "POST",
  "url": "http://localhost:8080/api/echo",
  "uri": "/api/echo",
  "queryString": null,
  "parameters": {},
  "headers": {
    "host": "localhost:8080",
    "content-type": "application/json",
    "content-length": "35"
  },
  "body": {
    "message": "Hello World",
    "id": 123
  },
  "duration": "8ms"
}
```

### PUT 请求

```bash
curl -X PUT "http://localhost:8080/api/echo" \
  -H "Content-Type: application/json" \
  -d '{"message":"Updated","id":456}'
```

### DELETE 请求

```bash
curl -X DELETE "http://localhost:8080/api/echo?id=123"
```

### 带路径参数的请求

```bash
# GET
curl "http://localhost:8080/api/echo/resource/123"

# POST
curl -X POST "http://localhost:8080/api/echo/resource/123" \
  -H "Content-Type: application/json" \
  -d '{"status":"active"}'

# PUT
curl -X PUT "http://localhost:8080/api/echo/resource/123" \
  -H "Content-Type: application/json" \
  -d '{"status":"updated"}'

# DELETE
curl -X DELETE "http://localhost:8080/api/echo/resource/123"
```

## 项目结构

```
spring-echo-server/
├── src/
│   ├── main/
│   │   ├── java/
│   │   │   └── com/
│   │   │       └── example/
│   │   │           └── echo/
│   │   │               ├── EchoServerApplication.java     # 主应用类
│   │   │               ├── EchoController.java            # Echo 控制器
│   │   │               ├── config/
│   │   │               │   └── WebConfig.java            # Web 配置（拦截器注册）
│   │   │               ├── interceptor/
│   │   │               │   └── PerformanceInterceptor.java # 性能拦截器
│   │   │               └── filter/
│   │   │                   ├── PerformanceFilter.java     # 性能 Filter
│   │   │                   └── ContentCachingResponseWrapper.java # 响应包装器
│   │   └── resources/
│   │       └── application.properties                    # 应用配置
├── pom.xml                                               # Maven 配置
├── Dockerfile                                            # Docker 镜像构建
├── docker-compose.yml                                    # Docker Compose 配置
└── README.md                                             # 项目说明
```

## 配置说明

服务默认运行在端口 8080，可以在 `application.properties` 中修改：

```properties
# 修改服务端口
server.port=9090

# 修改日志级别
logging.level.root=DEBUG
```

## 健康检查

Spring Boot Actuator 提供了健康检查端点：

```bash
curl "http://localhost:8080/actuator/health"
```

## Docker 部署

### 构建镜像

在项目根目录下执行：

```bash
docker build -t spring-echo-server:1.0.0 .
```

### 运行容器

```bash
# 基础运行
docker run -d -p 8080:8080 --name echo-server spring-echo-server:1.0.0

# 自定义端口
docker run -d -p 9090:8080 --name echo-server spring-echo-server:1.0.0

# 设置 JVM 参数
docker run -d -p 8080:8080 -e JAVA_OPTS="-Xms512m -Xmx1024m" --name echo-server spring-echo-server:1.0.0
```

### 测试 Docker 容器

```bash
curl "http://localhost:8080/api/echo?test=docker"
```

### 查看日志

```bash
docker logs -f echo-server
```

### 停止和删除容器

```bash
# 停止容器
docker stop echo-server

# 删除容器
docker rm echo-server

# 删除镜像
docker rmi spring-echo-server:1.0.0
```

### Docker Compose（可选）

创建 `docker-compose.yml` 文件：

```yaml
version: '3.8'

services:
  echo-server:
    image: spring-echo-server:1.0.0
    container_name: echo-server
    ports:
      - "8080:8080"
    environment:
      - JAVA_OPTS=-Xms256m -Xmx512m
    restart: unless-stopped
```

使用 Docker Compose 启动：

```bash
docker-compose up -d
```

## 使用场景

- API 调试和测试
- HTTP 请求分析
- 客户端请求验证
- 网络代理测试
- 集成测试辅助工具

## 许可证

MIT License
