# 多阶段构建 - 第一阶段：构建应用
FROM m.daocloud.io/docker.io/library/maven:3.8.6-openjdk-8 AS builder

# 设置工作目录
WORKDIR /app

# 注入阿里云 Maven 镜像配置（国内 CI 环境必要）
COPY settings.xml /root/.m2/settings.xml

# 复制 pom.xml 并下载依赖（利用 Docker 缓存）
COPY pom.xml .
RUN mvn dependency:go-offline -B

# 复制源代码
COPY src ./src

# 构建应用
RUN mvn clean package -DskipTests

# 第二阶段：运行应用
FROM m.daocloud.io/docker.io/library/openjdk:8-jre-slim

# 设置时区
ENV TZ=Asia/Shanghai
RUN apt-get update && apt-get install -y tzdata && \
    ln -snf /usr/share/zoneinfo/$TZ /etc/localtime && echo $TZ > /etc/timezone && \
    apt-get clean && rm -rf /var/lib/apt/lists/*

# 创建应用目录和用户
WORKDIR /app
RUN groupadd -r spring && useradd -r -g spring spring

# 从构建阶段复制 jar 文件
COPY --from=builder /app/target/spring-echo-server-1.0.0.jar app.jar

# 修改文件权限
RUN chown -R spring:spring /app

# 切换到非 root 用户
USER spring

# 暴露端口
EXPOSE 8080

# 设置 JVM 参数
ENV JAVA_OPTS="-Xms256m -Xmx512m -XX:+UseG1GC"

# 启动应用
ENTRYPOINT ["sh", "-c", "java $JAVA_OPTS -Djava.security.egd=file:/dev/./urandom -jar app.jar"]
