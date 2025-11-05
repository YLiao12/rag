package com.example.rag.service;

import com.example.rag.config.RagConfig;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.ai.chat.model.ChatModel;
import org.springframework.ai.chat.messages.UserMessage;
import org.springframework.ai.chat.prompt.Prompt;
import org.springframework.ai.document.Document;
import org.springframework.ai.vectorstore.SearchRequest;
import org.springframework.ai.vectorstore.VectorStore;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;

@Service
public class RagService {

    private static final Logger logger = LoggerFactory.getLogger(RagService.class);

    private final ChatModel chatModel;
    private final VectorStore vectorStore;
    private final RagConfig ragConfig;

    @Autowired
    public RagService(ChatModel chatModel, VectorStore vectorStore, RagConfig ragConfig) {
        this.chatModel = chatModel;
        this.vectorStore = vectorStore;
        this.ragConfig = ragConfig;
    }

    /**
     * 执行RAG查询
     * @param query 用户查询
     * @return RAG响应结果
     */
    public String query(String query) {
        logger.info("Processing RAG query: {}", query);

        if (!ragConfig.isRagEnabled()) {
            // 如果RAG未启用，直接使用Chat模型
            Prompt prompt = new Prompt(new UserMessage(query));
            return chatModel.call(prompt).getResult().getOutput().getContent();
        }

        // 1. 从向量存储中检索相关文档
        List<Document> relevantDocuments = retrieveRelevantDocuments(query);
        
        // 2. 构建包含上下文的提示
        String context = buildContext(relevantDocuments);
        
        // 3. 使用Chat模型生成回答
        String response = generateResponse(query, context);
        
        return response;
    }

    /**
     * 检索相关文档
     */
    private List<Document> retrieveRelevantDocuments(String query) {
        SearchRequest searchRequest = SearchRequest.query(query)
                .withTopK(ragConfig.getTopK())
                .withSimilarityThreshold(ragConfig.getSimilarityThreshold());

        List<Document> documents = vectorStore.similaritySearch(searchRequest);
        logger.info("Retrieved {} relevant documents", documents.size());
        
        return documents;
    }

    /**
     * 构建上下文信息
     */
    private String buildContext(List<Document> documents) {
        if (documents.isEmpty()) {
            return "没有找到相关的上下文信息。";
        }

        return documents.stream()
                .map(Document::getContent)
                .collect(Collectors.joining("\n\n---\n\n"));
    }

    /**
     * 生成回答
     */
    private String generateResponse(String query, String context) {
        String promptTemplate = """
                基于以下上下文信息回答问题。如果上下文中没有相关信息，请基于你的知识回答。
                
                上下文信息：
                %s
                
                问题：%s
                
                请提供详细、准确的回答：
                """;

        String promptText = String.format(promptTemplate, context, query);
        
        Prompt prompt = new Prompt(new UserMessage(promptText));
        return chatModel.call(prompt).getResult().getOutput().getContent();
    }

    /**
     * 添加文档到向量存储
     * @param content 文档内容
     * @param metadata 文档元数据
     */
    public void addDocument(String content, java.util.Map<String, Object> metadata) {
        Document document = new Document(content, metadata);
        vectorStore.add(List.of(document));
        logger.info("Added document to vector store");
    }

    /**
     * 批量添加文档
     */
    public void addDocuments(List<Document> documents) {
        vectorStore.add(documents);
        logger.info("Added {} documents to vector store", documents.size());
    }

    /**
     * 清空向量存储
     */
    public void clearVectorStore() {
        // SimpleVectorStore没有直接的clear方法，需要重新初始化
        logger.warn("Vector store clear not implemented for SimpleVectorStore");
    }
}

