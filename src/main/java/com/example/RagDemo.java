package com.example;

import dev.langchain4j.data.embedding.Embedding;
import dev.langchain4j.data.segment.TextSegment;
import dev.langchain4j.model.chat.ChatLanguageModel;
import dev.langchain4j.model.embedding.AllMiniLmL6V2QuantizedEmbeddingModel;
import dev.langchain4j.model.embedding.EmbeddingModel;
import dev.langchain4j.model.openai.OpenAiChatModel;
import dev.langchain4j.store.embedding.EmbeddingMatch;
import dev.langchain4j.store.embedding.EmbeddingSearchRequest;
import dev.langchain4j.store.embedding.EmbeddingStore;
import dev.langchain4j.store.embedding.inmemory.InMemoryEmbeddingStore;

import java.util.ArrayList;
import java.util.List;

/**
 * RAG Demo - 从 0 到 1 实现一个简单的 RAG 系统
 *
 * 运行说明：
 * 1. 启动 LM Studio：打开本地模型，开启 Server（默认端口 1234）
 * 2. 运行：mvn exec:java
 *
 * 说明：使用 In-Memory 向量库，无需 Docker，数据存储在内存中
 */
public class RagDemo {

    // LM Studio 默认配置
    private static final String LM_STUDIO_BASE_URL = "http://127.0.0.1:1234/v1";
    private static final String LM_STUDIO_MODEL = "qwen/qwen3-1.7b"; // LM Studio 中的模型名称

    private final EmbeddingStore<TextSegment> embeddingStore;
    private final EmbeddingModel embeddingModel;
    private final ChatLanguageModel llm;

    public RagDemo() {
        // 初始化 In-Memory 向量库（无需 Docker，数据存储在内存中）
        this.embeddingStore = new InMemoryEmbeddingStore<>();

        // 初始化本地 Embedding 模型（ONNX，无需 API Key）
        this.embeddingModel = new AllMiniLmL6V2QuantizedEmbeddingModel();

        // 初始化 LM Studio（OpenAI 兼容 API）
        this.llm = OpenAiChatModel.builder()
                .baseUrl(LM_STUDIO_BASE_URL)
                .apiKey("sk-lm-bB2iBHGF:LxjR1uzarcsxi3BNL67A") // LM Studio 不需要 API Key
                .modelName(LM_STUDIO_MODEL)
                .build();
    }

    /**
     * 步骤 1：准备文档
     */
    private List<String> prepareDocuments() {
        List<String> documents = new ArrayList<>();
        documents.add("Java 是一种面向对象的编程语言，由 Sun 公司于 1995 年发布。");
        documents.add("Spring 是 Java 生态系统中最流行的框架，用于构建企业级应用。");
        documents.add("RAG 是检索增强生成（Retrieval-Augmented Generation）的缩写。");
        documents.add("LangChain4j 是 LangChain 的 Java 版本，用于构建 LLM 应用。");
        documents.add("Chroma 是一个轻量级的向量数据库，适合入门学习。");
        return documents;
    }

    /**
     * 步骤 2：向量化入库
     */
    public void addDocuments(List<String> documents) {
        System.out.println("开始入库文档...");

        for (int i = 0; i < documents.size(); i++) {
            String doc = documents.get(i);

            // 文本 → 向量
            Embedding embedding = embeddingModel.embed(doc).content();

            // 创建 TextSegment（包含原文）
            TextSegment segment = TextSegment.from(doc);

            // 存储到向量库
            embeddingStore.add(embedding, segment);
        }

        System.out.println("✅ 已入库 " + documents.size() + " 篇文档");
    }

    /**
     * 步骤 3：检索相关文档
     */
    public List<String> query(String question, int maxResults) {
        // 问题向量化
        Embedding questionEmbedding = embeddingModel.embed(question).content();

        // 检索最相关的文档片段
        EmbeddingSearchRequest request = EmbeddingSearchRequest.builder()
                .queryEmbedding(questionEmbedding)
                .maxResults(maxResults)
                .build();

        List<EmbeddingMatch<TextSegment>> matches = embeddingStore.search(request).matches();

        // 返回原文
        List<String> results = new ArrayList<>();
        for (EmbeddingMatch<TextSegment> match : matches) {
            results.add(match.embedded().text());
        }

        return results;
    }

    /**
     * 步骤 4：调用 LLM 生成答案
     */
    public String answer(String question) {
        // 检索相关文档
        List<String> context = query(question, 3);

        // 拼接 Prompt
        StringBuilder promptBuilder = new StringBuilder();
        promptBuilder.append("基于以下信息回答问题：\n\n");
        for (String doc : context) {
            promptBuilder.append("- ").append(doc).append("\n");
        }
        promptBuilder.append("\n问题：").append(question);

        String prompt = promptBuilder.toString();

        // 调用本地 LLM（LM Studio）
        String answer = llm.generate(prompt);

        return answer;
    }

    /**
     * 仅检索（不调用 LLM）
     */
    public String searchOnly(String question) {
        List<String> context = query(question, 3);

        StringBuilder result = new StringBuilder();
        result.append("检索到的相关文档：\n\n");
        for (int i = 0; i < context.size(); i++) {
            result.append(i + 1).append(". ").append(context.get(i)).append("\n");
        }

        return result.toString();
    }

    public static void main(String[] args) {
        System.out.println("🚀 Java RAG Demo 启动...\n");

        RagDemo demo = new RagDemo();

        // 准备文档
        List<String> documents = demo.prepareDocuments();
        System.out.println("📚 准备文档：" + documents.size() + " 篇\n");

        // 入库
        demo.addDocuments(documents);
        System.out.println();

        // 测试检索
        System.out.println("🔍 测试检索：");
        String question1 = "什么是 RAG？";
        System.out.println("问题：" + question1);
        String searchResult = demo.searchOnly(question1);
        System.out.println(searchResult);
        System.out.println();

        // 测试完整 RAG（需要 LM Studio 运行中）
        try {
            System.out.println("🤖 测试完整 RAG（调用本地 LLM）：");
            String question2 = "Java 是什么时候发布的？";
            System.out.println("问题：" + question2);
            String answer = demo.answer(question2);
            System.out.println("答案：" + answer);
        } catch (Exception e) {
            System.out.println("⚠️  LLM 调用失败：" + e.getMessage());
            System.out.println("   请确保 LM Studio 已启动并开启 Server（端口 1234）");
        }

        System.out.println("\n✅ Demo 运行完成！");
    }
}
