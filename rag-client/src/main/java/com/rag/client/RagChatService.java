package com.rag.client;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import dev.langchain4j.data.embedding.Embedding;
import dev.langchain4j.data.segment.TextSegment;
import dev.langchain4j.model.chat.ChatLanguageModel;
import dev.langchain4j.model.embedding.EmbeddingModel;
import dev.langchain4j.store.embedding.EmbeddingMatch;
import dev.langchain4j.store.embedding.EmbeddingSearchRequest;
import dev.langchain4j.store.embedding.EmbeddingSearchResult;
import dev.langchain4j.store.embedding.EmbeddingStore;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import java.util.*;

@Service
public class RagChatService {

    private static final Logger log = LoggerFactory.getLogger(RagChatService.class);

    private final EmbeddingModel embeddingModel;
    private final EmbeddingStore<TextSegment> embeddingStore;
    private final ChatLanguageModel chatModel;
    private final ObjectMapper mapper = new ObjectMapper();

    public RagChatService(EmbeddingModel embeddingModel,
                          EmbeddingStore<TextSegment> embeddingStore,
                          ChatLanguageModel chatModel) {
        this.embeddingModel = embeddingModel;
        this.embeddingStore = embeddingStore;
        this.chatModel = chatModel;
    }

    /**
     * 搜索知识库，返回纯文本结果（供 Agent Tool 调用）.
     */
    public String search(String query) {
        try {
            Embedding queryEmb = embeddingModel.embed(query).content();
            EmbeddingSearchResult<TextSegment> result = embeddingStore.search(
                EmbeddingSearchRequest.builder()
                    .queryEmbedding(queryEmb)
                    .maxResults(5)
                    .minScore(0.5)
                    .build()
            );

            StringBuilder sb = new StringBuilder();
            if (result.matches().isEmpty()) {
                return "未找到相关内容";
            }
            int idx = 1;
            for (EmbeddingMatch<TextSegment> m : result.matches()) {
                TextSegment seg = m.embedded();
                String fileName = seg.metadata().getString("file_name");
                sb.append("[来源").append(idx).append("] 文件: ").append(fileName).append("\n");
                sb.append(seg.text()).append("\n\n");
                idx++;
            }
            return sb.toString();
        } catch (Exception e) {
            log.error("搜索失败", e);
            return "搜索出错: " + e.getMessage();
        }
    }

    /**
     * RAG 问答，返回 JSON: {"answer":"...","sources":[...]}
     * @param kbIds 知识库ID列表，为空则搜全部
     */
    public String chat(String question, List<Long> kbIds) {
        try {
            // 1. 检索（多取一些，方便后续过滤）
            Embedding queryEmb = embeddingModel.embed(question).content();
            int fetchSize = (kbIds != null && !kbIds.isEmpty()) ? 20 : 5;
            EmbeddingSearchResult<TextSegment> result = embeddingStore.search(
                EmbeddingSearchRequest.builder()
                    .queryEmbedding(queryEmb)
                    .maxResults(fetchSize)
                    .minScore(0.5)
                    .build()
            );

            List<Map<String, Object>> sources = new ArrayList<>();
            StringBuilder context = new StringBuilder();
            int idx = 1;
            for (EmbeddingMatch<TextSegment> m : result.matches()) {
                // KB过滤：无 kb_id 的旧文档视为全局文档，不过滤
                if (kbIds != null && !kbIds.isEmpty()) {
                    String chunkKbId = m.embedded().metadata().getString("kb_id");
                    if (chunkKbId != null && !kbIds.contains(Long.parseLong(chunkKbId))) {
                        continue;
                    }
                }
                if (idx > 5) break; // 最多5条
                TextSegment seg = m.embedded();
                context.append("[").append(idx).append("] ").append(seg.text()).append("\n\n");
                Map<String, Object> src = new LinkedHashMap<>();
                src.put("position", idx);
                src.put("document_name", seg.metadata().getString("file_name"));
                src.put("content", seg.text().length() > 300 ?
                    seg.text().substring(0, 300) + "..." : seg.text());
                src.put("score", Math.round(m.score() * 100.0) / 100.0);
                sources.add(src);
                idx++;
            }

            // 2. 构建 prompt
            String prompt;
            if (!sources.isEmpty()) {
                prompt = "请根据参考内容回答问题，引用时标注来源编号。\n\n参考：\n" +
                    context + "\n问题：" + question + "\n回答：";
            } else {
                prompt = question;
            }

            // 3. 生成
            String answer = chatModel.generate(prompt);

            // 4. 封装结果
            Map<String, Object> resp = new LinkedHashMap<>();
            resp.put("answer", answer);
            resp.put("sources", sources);
            return mapper.writeValueAsString(resp);

        } catch (Exception e) {
            log.error("RAG 问答失败", e);
            try {
                return mapper.writeValueAsString(Map.of("answer", "问答失败: " + e.getMessage(), "sources", List.of()));
            } catch (JsonProcessingException ex) {
                return "{\"answer\":\"系统错误\",\"sources\":[]}";
            }
        }
    }
}
