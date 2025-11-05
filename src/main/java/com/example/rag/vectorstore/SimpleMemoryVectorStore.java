package com.example.rag.vectorstore;

import org.springframework.ai.document.Document;
import org.springframework.ai.embedding.EmbeddingModel;
import org.springframework.ai.vectorstore.SearchRequest;
import org.springframework.ai.vectorstore.VectorStore;
import org.springframework.util.Assert;

import java.util.*;
import java.util.stream.Collectors;

/**
 * 简单的内存向量存储实现
 * 用于开发和测试环境
 */
public class SimpleMemoryVectorStore implements VectorStore {

    private final EmbeddingModel embeddingModel;
    private final Map<String, Document> documents = new HashMap<>();
    private final Map<String, float[]> embeddings = new HashMap<>();

    public SimpleMemoryVectorStore(EmbeddingModel embeddingModel) {
        Assert.notNull(embeddingModel, "EmbeddingModel must not be null");
        this.embeddingModel = embeddingModel;
    }

    @Override
    public void add(List<Document> documents) {
        for (Document document : documents) {
            String id = document.getId() != null ? document.getId() : UUID.randomUUID().toString();
            this.documents.put(id, document);
            
            // 生成嵌入向量
            float[] embedding = embeddingModel.embed(document);
            this.embeddings.put(id, embedding);
        }
    }

    @Override
    public Optional<Boolean> delete(List<String> idList) {
        for (String id : idList) {
            documents.remove(id);
            embeddings.remove(id);
        }
        return Optional.of(true);
    }

    @Override
    public List<Document> similaritySearch(SearchRequest searchRequest) {
        String query = searchRequest.getQuery();
        int topK = searchRequest.getTopK() > 0 ? searchRequest.getTopK() : 4;
        Double similarityThreshold = searchRequest.getSimilarityThreshold();

        // 生成查询向量的嵌入
        float[] queryEmbedding = embeddingModel.embed(query);

        // 计算相似度并排序
        List<DocumentScore> scoredDocuments = new ArrayList<>();
        for (Map.Entry<String, Document> entry : documents.entrySet()) {
            String id = entry.getKey();
            Document document = entry.getValue();
            float[] docEmbedding = embeddings.get(id);

            if (docEmbedding != null) {
                double similarity = cosineSimilarity(queryEmbedding, docEmbedding);
                
                // 应用相似度阈值
                if (similarityThreshold == null || similarity >= similarityThreshold) {
                    scoredDocuments.add(new DocumentScore(document, similarity));
                }
            }
        }

        // 按相似度降序排序
        scoredDocuments.sort((a, b) -> Double.compare(b.score, a.score));

        // 返回topK个文档
        return scoredDocuments.stream()
                .limit(topK)
                .map(ds -> ds.document)
                .collect(Collectors.toList());
    }

    /**
     * 计算余弦相似度
     */
    private double cosineSimilarity(float[] vec1, float[] vec2) {
        if (vec1.length != vec2.length) {
            throw new IllegalArgumentException("Vectors must have the same dimension");
        }

        double dotProduct = 0.0;
        double norm1 = 0.0;
        double norm2 = 0.0;

        for (int i = 0; i < vec1.length; i++) {
            dotProduct += vec1[i] * vec2[i];
            norm1 += vec1[i] * vec1[i];
            norm2 += vec2[i] * vec2[i];
        }

        double denominator = Math.sqrt(norm1) * Math.sqrt(norm2);
        if (denominator == 0.0) {
            return 0.0;
        }

        return dotProduct / denominator;
    }

    /**
     * 文档和相似度分数的包装类
     */
    private static class DocumentScore {
        final Document document;
        final double score;

        DocumentScore(Document document, double score) {
            this.document = document;
            this.score = score;
        }
    }
}

