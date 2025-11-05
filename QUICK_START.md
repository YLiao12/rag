# 快速开始指南

## 前置条件

1. **JDK 17+** - 确保已安装Java 17或更高版本
   ```bash
   java -version
   ```

2. **Maven 3.6+** - 确保已安装Maven
   ```bash
   mvn -version
   ```

3. **远程模型服务** - 确保Windows机器上的Chat模型和Embedding模型已启动并可通过网络访问

## 配置步骤

### 1. 配置远程模型地址

编辑 `src/main/resources/application.yml`，将以下占位符替换为实际值：

- `YOUR_WINDOWS_IP`: Windows机器的IP地址
- `PORT`: 模型服务的端口号
- `your-api-key-here`: API密钥（如果需要）

示例：
```yaml
spring:
  ai:
    openai:
      chat:
        options:
          base-url: http://192.168.1.100:8000/v1
          api-key: sk-xxxxxxxxxxxxx
      embedding:
        options:
          base-url: http://192.168.1.100:8000/v1
          api-key: sk-xxxxxxxxxxxxx
```

### 2. 测试远程模型连接

确保远程模型服务提供OpenAI兼容的API接口：

**Chat模型端点**：
- `POST /v1/chat/completions`

**Embedding模型端点**：
- `POST /v1/embeddings`

可以使用curl测试：
```bash
curl http://YOUR_WINDOWS_IP:PORT/v1/models
```

## 运行应用

### 方式1: 使用启动脚本（推荐）

```bash
./run.sh
```

### 方式2: 使用Maven命令

```bash
mvn clean install
mvn spring-boot:run
```

### 方式3: 使用JAR文件

```bash
mvn clean package
java -jar target/rag-application-1.0.0.jar
```

## 验证应用

### 1. 健康检查

```bash
curl http://localhost:8080/api/rag/health
```

预期响应：
```json
{
  "status": "UP",
  "service": "RAG Application"
}
```

### 2. 添加测试文档

```bash
curl -X POST http://localhost:8080/api/rag/documents \
  -H "Content-Type: application/json" \
  -d '{
    "content": "Spring AI是Spring框架的AI扩展，提供了与各种AI模型集成的能力。",
    "metadata": {
      "title": "Spring AI介绍",
      "source": "技术文档"
    }
  }'
```

### 3. 执行RAG查询

```bash
curl -X POST http://localhost:8080/api/rag/query \
  -H "Content-Type: application/json" \
  -d '{
    "query": "什么是Spring AI？"
  }'
```

## 常见问题

### 1. 连接远程模型失败

**问题**: 无法连接到远程Windows机器上的模型服务

**解决方案**:
- 检查Windows机器上的防火墙设置
- 确认模型服务正在运行
- 验证IP地址和端口是否正确
- 检查网络连接

### 2. API密钥错误

**问题**: 收到401或403错误

**解决方案**:
- 检查`application.yml`中的API密钥配置
- 确认远程模型服务是否需要API密钥
- 使用环境变量设置API密钥：`export OPENAI_API_KEY=your-key`

### 3. 模型响应格式不兼容

**问题**: 模型返回的响应格式不符合OpenAI标准

**解决方案**:
- 确保远程模型服务提供OpenAI兼容的API接口
- 检查模型服务的文档，确认API格式
- 可能需要调整配置或代码以适配特定的模型服务

### 4. 向量存储初始化失败

**问题**: 向量存储无法初始化

**解决方案**:
- 检查临时目录的写入权限
- 确认Embedding模型配置正确
- 查看日志获取详细错误信息

## 下一步

1. **添加更多文档**: 通过API接口添加更多文档到向量存储
2. **调整RAG参数**: 在`application.yml`中调整`top-k`和`similarity-threshold`
3. **集成文档解析器**: 添加PDF、Word等文档解析功能
4. **升级向量存储**: 考虑使用Redis或PostgreSQL作为向量存储

## 获取帮助

如果遇到问题，请检查：
1. 应用日志输出
2. `application.yml`配置
3. 远程模型服务的状态和日志
4. 网络连接情况

