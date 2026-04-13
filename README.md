# Java RAG Demo

LangChain4j + Chroma RAG 示例项目，配套文章《Java 开发做 RAG 知识库：从概念到全流程落地》

## 快速开始

### 1. 环境要求

- JDK 17+
- Maven 3.6+
- Docker（运行 Chroma）
- LM Studio（本地 LLM）

### 2. 启动 Chroma 向量库

```bash
docker run -p 8000:8000 chromadb/chroma
```

### 3. 启动 LM Studio

1. 下载并安装 LM Studio：https://lmstudio.ai/
2. 下载一个本地模型（推荐：Qwen2.5、Llama3 等）
3. 点击 **Start Server** 按钮（默认端口 1234）
4. 确保 Server 状态为运行中

### 4. 运行 Demo

```bash
mvn clean compile
mvn exec:java
```

## 项目结构

```
java-rag-demo/
├── pom.xml                          # Maven 配置
└── src/main/java/com/example/
    └── RagDemo.java                 # 主程序
```

## 代码说明

### 核心流程

1. **初始化**：
   - 连接 Chroma 向量库
   - 加载本地 Embedding 模型（ONNX，无需 API）
   - 连接 LM Studio（OpenAI 兼容 API）

2. **文档入库**：文本 → 向量化 → 存储到 Chroma

3. **检索**：问题 → 向量化 → 检索相似向量 → 返回原文

4. **生成答案**：检索结果 + 问题 → Prompt → LM Studio → 答案

### 依赖说明

- `langchain4j`：RAG 框架核心
- `langchain4j-chroma`：Chroma 向量库集成
- `langchain4j-open-ai`：OpenAI 兼容 API（用于 LM Studio）
- `langchain4j-embeddings-all-minilm-l6-v2-q`：本地 Embedding 模型（ONNX）

### 本地模型优势

- ✅ 无需 API Key，完全免费
- ✅ 数据不出域，安全
- ✅ 离线运行，无网络依赖
- ✅ 响应速度快

## 常见问题

### Q: Chroma 启动失败？
A: 确保 Docker 正常运行，端口 8000 未被占用。

### Q: LM Studio 连接失败？
A: 确保 LM Studio 已启动并点击 **Start Server**，默认端口 1234。

### Q: 想更换 Embedding 模型？
A: 修改 pom.xml 中的 `langchain4j-embeddings-all-minilm-l6-v2-q` 为其他 ONNX 模型。

### Q: 想用其他 LLM？
A: 修改 `RagDemo.java` 中的 LLM 初始化代码，LangChain4j 支持多种 LLM 提供商。

## 扩展阅读

- LangChain4j 官方文档：https://docs.langchain4j.dev/
- Chroma 文档：https://docs.trychroma.com/
- LM Studio 官网：https://lmstudio.ai/
- 配套文章：《Java 开发做 RAG 知识库：从概念到全流程落地》

## License

MIT
