package com.rag.client.config;

import dev.langchain4j.model.dashscope.QwenChatModel;
import dev.langchain4j.model.dashscope.QwenEmbeddingModel;
import dev.langchain4j.model.chat.ChatLanguageModel;
import dev.langchain4j.model.embedding.EmbeddingModel;
import dev.langchain4j.store.embedding.EmbeddingStore;
import dev.langchain4j.store.embedding.pgvector.PgVectorEmbeddingStore;
import dev.langchain4j.data.segment.TextSegment;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class RAGConfig {

    @Value("${DASHSCOPE_API_KEY:}")
    private String dashscopeApiKey;

    @Value("${pgvector.host:localhost}")
    private String pgHost;

    @Value("${pgvector.port:5433}")
    private int pgPort;

    @Value("${pgvector.database:rag_vectors}")
    private String pgDb;

    @Value("${pgvector.user:raguser}")
    private String pgUser;

    @Value("${pgvector.password:ragpass}")
    private String pgPassword;

    @Bean
    public EmbeddingModel embeddingModel() {
        return QwenEmbeddingModel.builder()
            .apiKey(dashscopeApiKey)
            .modelName("text-embedding-v2")
            .build();
    }

    @Bean
    public ChatLanguageModel chatModel() {
        return QwenChatModel.builder()
            .apiKey(dashscopeApiKey)
            .modelName("qwen-max")
            .build();
    }

    @Bean
    public EmbeddingStore<TextSegment> embeddingStore() {
        return PgVectorEmbeddingStore.builder()
            .host(pgHost)
            .port(pgPort)
            .database(pgDb)
            .user(pgUser)
            .password(pgPassword)
            .table("rag_embeddings")
            .dimension(1536)
            .useIndex(true)
            .indexListSize(100)
            .createTable(true)
            .dropTableFirst(false)
            .build();
    }
}
