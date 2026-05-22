package com.rag.client.config;

import com.rag.client.RagAgent;
import com.rag.client.ToolService;
import dev.langchain4j.memory.chat.ChatMemoryProvider;
import dev.langchain4j.memory.chat.MessageWindowChatMemory;
import dev.langchain4j.model.dashscope.QwenChatModel;
import dev.langchain4j.model.dashscope.QwenEmbeddingModel;
import dev.langchain4j.model.chat.ChatLanguageModel;
import dev.langchain4j.model.embedding.EmbeddingModel;
import dev.langchain4j.service.AiServices;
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

    @Bean
    public RagAgent ragAgent(ChatLanguageModel chatModel, ToolService toolService) {
        // 内存窗口 100 条足够覆盖长对话，重启后从 DB 恢复历史显示
        ChatMemoryProvider memoryProvider = memoryId ->
            MessageWindowChatMemory.withMaxMessages(100);
        return AiServices.builder(RagAgent.class)
            .chatLanguageModel(chatModel)
            .tools(toolService)
            .chatMemoryProvider(memoryProvider)
            .build();
    }
}
