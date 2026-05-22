package com.rag.client;

import dev.langchain4j.service.MemoryId;
import dev.langchain4j.service.Result;
import dev.langchain4j.service.SystemMessage;
import dev.langchain4j.service.UserMessage;

/**
 * RAG Agent 接口 — LLM 可自主决定是否调用工具、调用几次.
 * 由 AiServices.builder() 在 RAGConfig 中创建代理实例.
 */
public interface RagAgent {

    @SystemMessage("""
        你是一个智能知识库助手。你有权使用以下工具：
        - searchKnowledgeBase: 搜索知识库中的文档内容

        规则：
        1. 如果用户的问题可能在知识库中找到答案，必须先调用 searchKnowledgeBase 搜索
        2. 搜索时使用具体的自然语言关键词，而不是重复用户的整个问题
        3. 回答时引用搜索结果的来源编号，例如 "根据[来源1]..."
        4. 如果搜索无结果，诚实告知用户
        5. 如果用户只是打招呼、闲聊或问常识性问题，直接回答即可
        """)
    Result<String> chat(@MemoryId String conversationId, @UserMessage String question);
}
