package com.rag.client;

import dev.langchain4j.agent.tool.P;
import dev.langchain4j.agent.tool.Tool;
import org.springframework.stereotype.Component;

/**
 * Agent 工具集 — 暴露给 LLM 调用的能力.
 */
@Component
public class ToolService {

    private final RagChatService ragChatService;

    public ToolService(RagChatService ragChatService) {
        this.ragChatService = ragChatService;
    }

    @Tool("搜索知识库中的文档内容。当你需要查找某个话题的具体信息时调用此工具")
    public String searchKnowledgeBase(
            @P("搜索关键词或问题，用自然语言描述你想找什么") String query) {
        return ragChatService.search(query);
    }
}
