# Spring AI RAG 应用框架

这是一个基于 Spring AI 的 RAG（检索增强生成）应用框架，支持使用部署在远程 Windows 机器上的 Chat 模型和 Embedding 模型。

## 功能特性

- ✅ 基于 Spring AI 框架构建
- ✅ 支持远程 Chat 模型和 Embedding 模型
- ✅ 向量存储和相似度检索
- ✅ RESTful API 接口
- ✅ 文档管理和批量导入
- ✅ 可配置的 RAG 参数

## 技术栈

- Spring Boot 3.2.0
- Spring AI 1.0.0-M4
- Java 17+
- Maven

## 快速开始

### 1. 环境要求

- JDK 17 或更高版本
- Maven 3.6+
- 远程 Windows 机器上部署的 Chat 模型和 Embedding 模型（需要提供 OpenAI 兼容的 API 接口）

### 2. 配置远程模型

编辑 `src/main/resources/application.yml` 文件，配置远程模型的地址：

```yaml
spring:
  ai:
    openai:
      chat:
        options:
          base-url: http://YOUR_WINDOWS_IP:PORT/v1  # 替换为实际的IP和端口
          api-key: ${OPENAI_API_KEY:your-api-key-here}
          model: ${CHAT_MODEL_NAME:gpt-3.5-turbo}
      embedding:
        options:
          base-url: http://YOUR_WINDOWS_IP:PORT/v1  # 替换为实际的IP和端口
          api-key: ${OPENAI_API_KEY:your-api-key-here}
          model: ${EMBEDDING_MODEL_NAME:text-embedding-ada-002}
```

### 3. 构建项目

```bash
mvn clean install
```

### 4. 运行应用

```bash
mvn spring-boot:run
```

或者：

```bash
java -jar target/rag-application-1.0.0.jar
```

应用将在 `http://localhost:8080` 启动。

## API 接口

### 1. RAG 查询

**POST** `/api/rag/query`

请求体：
```json
{
  "query": "你的问题"
}
```

响应：
```json
{
  "answer": "AI生成的回答",
  "query": "你的问题",
  "documentCount": 0,
  "timestamp": 1234567890
}
```

### 2. 添加文档

**POST** `/api/rag/documents`

请求体：
```json
{
  "content": "文档内容",
  "metadata": {
    "title": "文档标题",
    "source": "文档来源"
  }
}
```

### 3. 批量添加文档

**POST** `/api/rag/documents/batch`

请求体：
```json
[
  {
    "content": "文档1内容",
    "metadata": {"title": "文档1"}
  },
  {
    "content": "文档2内容",
    "metadata": {"title": "文档2"}
  }
]
```

### 4. 健康检查

**GET** `/api/rag/health`

## 使用示例

### 使用 curl 进行查询

```bash
curl -X POST http://localhost:8080/api/rag/query \
  -H "Content-Type: application/json" \
  -d '{
    "query": "什么是RAG？"
  }'
```

### 添加文档

```bash
curl -X POST http://localhost:8080/api/rag/documents \
  -H "Content-Type: application/json" \
  -d '{
    "content": "RAG（Retrieval-Augmented Generation）是一种结合了信息检索和生成模型的技术。",
    "metadata": {
      "title": "RAG介绍",
      "source": "技术文档"
    }
  }'
```

## 配置说明

### RAG 配置参数

在 `application.yml` 中可以配置以下参数：

- `rag.top-k`: 检索相关文档的数量（默认：5）
- `rag.similarity-threshold`: 相似度阈值（默认：0.7）
- `rag.enabled`: 是否启用 RAG（默认：true）

### 环境变量

可以通过环境变量覆盖配置：

```bash
export OPENAI_API_KEY=your-api-key
export CHAT_MODEL_NAME=your-chat-model
export EMBEDDING_MODEL_NAME=your-embedding-model
```

## 项目结构

```
rag/
├── src/
│   ├── main/
│   │   ├── java/
│   │   │   └── com/example/rag/
│   │   │       ├── RagApplication.java          # 主应用类
│   │   │       ├── config/
│   │   │       │   └── RagConfig.java           # RAG配置类
│   │   │       ├── controller/
│   │   │       │   ├── RagController.java       # REST控制器
│   │   │       │   └── GlobalExceptionHandler.java  # 异常处理
│   │   │       ├── service/
│   │   │       │   └── RagService.java          # RAG服务类
│   │   │       └── dto/
│   │   │           ├── RagRequest.java          # 请求DTO
│   │   │           ├── RagResponse.java         # 响应DTO
│   │   │           └── DocumentRequest.java     # 文档请求DTO
│   │   └── resources/
│   │       └── application.yml                  # 配置文件
│   └── test/
├── pom.xml                                       # Maven配置
└── README.md                                     # 本文档
```

## 下一步开发建议

1. **向量存储升级**：当前使用内存存储，生产环境建议使用：
   - Redis Vector Store
   - PostgreSQL with pgvector
   - Milvus
   - Pinecone

2. **文档处理**：添加文档解析器支持：
   - PDF 文档
   - Word 文档
   - Markdown 文档
   - 网页内容

3. **分块策略**：实现文档分块和预处理：
   - 按段落分块
   - 按句子分块
   - 重叠窗口策略

4. **缓存机制**：添加查询结果缓存

5. **监控和日志**：集成监控和日志系统

## 注意事项

- 确保远程 Windows 机器上的模型服务提供 OpenAI 兼容的 API 接口
- 确保网络连接正常，能够访问远程模型服务
- 生产环境建议使用持久化的向量存储
- 注意 API Key 的安全性，不要将密钥提交到代码仓库

## 许可证

MIT License

