package com.rag.server.service;

import com.rag.server.model.entity.Conversation;
import com.rag.server.model.entity.Message;
import org.springframework.web.servlet.mvc.method.annotation.SseEmitter;

import org.springframework.data.domain.Page;

import java.util.List;

public interface ChatService {
    SseEmitter sendMessage(String question, String conversationId, List<Long> kbIds);
    List<Conversation> listConversations();
    Page<Conversation> listConversationsPaged(int page, int size);
    List<Conversation> searchConversations(String keyword);
    Page<Conversation> searchConversationsPaged(String keyword, int page, int size);
    List<Message> getConversationMessages(Long conversationId);
    void deleteConversation(Long conversationId);
}
