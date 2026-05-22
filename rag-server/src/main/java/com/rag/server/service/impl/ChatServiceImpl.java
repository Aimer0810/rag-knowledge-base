package com.rag.server.service.impl;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.rag.client.RagChatService;
import com.rag.common.exception.BusinessException;
import com.rag.common.exception.ErrorCode;
import com.rag.server.model.entity.Conversation;
import com.rag.server.model.entity.Message;
import com.rag.server.model.entity.User;
import com.rag.server.repository.ConversationRepository;
import com.rag.server.repository.MessageRepository;
import com.rag.server.service.ChatService;
import com.rag.server.service.UserService;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;
import org.springframework.web.servlet.mvc.method.annotation.SseEmitter;

import java.io.IOException;
import java.util.List;
import java.util.Map;

@Service
public class ChatServiceImpl implements ChatService {

    private final RagChatService ragChatService;
    private final com.rag.client.RagAgent ragAgent;
    private final ConversationRepository conversationRepository;
    private final MessageRepository messageRepository;
    private final UserService userService;
    private final ObjectMapper mapper = new ObjectMapper();

    public ChatServiceImpl(RagChatService ragChatService,
                           com.rag.client.RagAgent ragAgent,
                           ConversationRepository conversationRepository,
                           MessageRepository messageRepository,
                           UserService userService) {
        this.ragChatService = ragChatService;
        this.ragAgent = ragAgent;
        this.conversationRepository = conversationRepository;
        this.messageRepository = messageRepository;
        this.userService = userService;
    }

    @Override
    public SseEmitter sendMessage(String question, String conversationId, List<Long> kbIds) {
        User user = userService.getCurrentUser();
        SseEmitter emitter = new SseEmitter(120000L);

        Conversation conv;
        if (conversationId != null && !conversationId.isEmpty()) {
            conv = conversationRepository.findById(Long.parseLong(conversationId))
                .orElseThrow(() -> new BusinessException(ErrorCode.NOT_FOUND, "对话不存在"));
        } else {
            conv = new Conversation();
            conv.setUser(user);
            conv.setTitle(question.length() > 50 ? question.substring(0, 50) : question);
            conv = conversationRepository.save(conv);
        }

        Conversation finalConv = conv;

        try {
            // Agent 自动决策：是否搜索、搜索什么
            dev.langchain4j.service.Result<String> agentResult =
                ragAgent.chat(finalConv.getId().toString(), question);
            String answer = agentResult.content();

            // Agent 的回答已包含引用，提取 sources 信息用于前端展示
            @SuppressWarnings("unchecked")
            List<Map<String, Object>> sources = (List<Map<String, Object>>) (Object) List.of();

            Message msg = new Message();
            msg.setConversation(finalConv);
            msg.setQuestion(question);
            msg.setAnswer(answer);
            msg.setRetrieverResourcesJson(mapper.writeValueAsString(sources));
            messageRepository.save(msg);

            // SSE 流式返回
            for (int i = 0; i < answer.length(); i += 10) {
                String chunk = answer.substring(i, Math.min(i + 10, answer.length()));
                emitter.send(SseEmitter.event().name("message")
                    .data("{\"event\":\"message\",\"answer\":\"" + escapeJson(chunk) + "\"}"));
            }
            emitter.send(SseEmitter.event().name("message")
                .data("{\"event\":\"message_end\",\"conversation_id\":" + finalConv.getId() +
                    ",\"retriever_resources\":" + mapper.writeValueAsString(sources) + "}"));
            emitter.complete();
        } catch (Exception e) {
            try {
                emitter.send(SseEmitter.event().name("message")
                    .data("{\"event\":\"message\",\"answer\":\"系统错误: " + escapeJson(e.getMessage()) + "\"}"));
            } catch (IOException ignored) {}
            emitter.complete();
        }

        return emitter;
    }

    @Override
    public List<Conversation> listConversations() {
        return conversationRepository.findByUserOrderByCreatedAtDesc(userService.getCurrentUser());
    }

    @Override
    public Page<Conversation> listConversationsPaged(int page, int size) {
        return conversationRepository.findByUserOrderByCreatedAtDesc(
            userService.getCurrentUser(), PageRequest.of(page, size));
    }

    @Override
    public List<Conversation> searchConversations(String keyword) {
        return conversationRepository.findByUserAndTitleContainingIgnoreCaseOrderByCreatedAtDesc(
            userService.getCurrentUser(), keyword);
    }

    @Override
    public Page<Conversation> searchConversationsPaged(String keyword, int page, int size) {
        return conversationRepository.findByUserAndTitleContainingIgnoreCaseOrderByCreatedAtDesc(
            userService.getCurrentUser(), keyword, PageRequest.of(page, size));
    }

    @Override
    public List<Message> getConversationMessages(Long conversationId) {
        return messageRepository.findByConversationIdOrderByCreatedAtAsc(conversationId);
    }

    @Override
    @org.springframework.transaction.annotation.Transactional
    public void deleteConversation(Long conversationId) {
        messageRepository.deleteAll(messageRepository.findByConversationIdOrderByCreatedAtAsc(conversationId));
        conversationRepository.deleteById(conversationId);
    }

    private String escapeJson(String s) {
        return s.replace("\\", "\\\\").replace("\"", "\\\"")
                .replace("\n", "\\n").replace("\r", "\\r").replace("\t", "\\t");
    }
}
