package com.example.rag.config;

import org.springframework.ai.embedding.EmbeddingModel;
import org.springframework.ai.vectorstore.PgVectorStore;
import org.springframework.ai.vectorstore.VectorStore;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.jdbc.core.JdbcTemplate;

import javax.sql.DataSource;

@Configuration
public class RagConfig {

    @Value("${rag.top-k:5}")
    private int topK;

    @Value("${rag.similarity-threshold:0.7}")
    private double similarityThreshold;

    @Value("${rag.enabled:true}")
    private boolean ragEnabled;

    /**
     * 配置pgvector向量存储
     * 使用PostgreSQL + pgvector作为向量存储
     * 提供持久化存储和高性能向量搜索
     */
    @Bean
    @ConditionalOnProperty(name = "spring.ai.pgvector.enabled", havingValue = "true", matchIfMissing = true)
    public VectorStore vectorStore(DataSource dataSource, EmbeddingModel embeddingModel) {
        JdbcTemplate jdbcTemplate = new JdbcTemplate(dataSource);
        
        // 使用PgVectorStore的Builder，使用最简单的配置
        // Spring AI会自动处理表创建和索引
        return new PgVectorStore.Builder(jdbcTemplate, embeddingModel)
                .build();
    }

    public int getTopK() {
        return topK;
    }

    public double getSimilarityThreshold() {
        return similarityThreshold;
    }

    public boolean isRagEnabled() {
        return ragEnabled;
    }
}

