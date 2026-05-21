package com.rag.server.model.vo;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.rag.server.model.entity.Message;
import java.util.Collections;
import java.util.List;
import java.util.Map;

public class MessageVO {
    private Long id;
    private Long conversationId;
    private String question;
    private String answer;
    private List<Map<String, Object>> retrieverResources;
    private String createdAt;

    @SuppressWarnings("unchecked")
    public static MessageVO from(Message msg) {
        MessageVO vo = new MessageVO();
        vo.id = msg.getId();
        vo.conversationId = msg.getConversation().getId();
        vo.question = msg.getQuestion();
        vo.answer = msg.getAnswer();
        try {
            vo.retrieverResources = msg.getRetrieverResourcesJson() != null
                ? new ObjectMapper().readValue(msg.getRetrieverResourcesJson(), List.class)
                : Collections.emptyList();
        } catch (JsonProcessingException e) {
            vo.retrieverResources = Collections.emptyList();
        }
        vo.createdAt = msg.getCreatedAt().toString();
        return vo;
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public Long getConversationId() { return conversationId; }
    public void setConversationId(Long conversationId) { this.conversationId = conversationId; }
    public String getQuestion() { return question; }
    public void setQuestion(String question) { this.question = question; }
    public String getAnswer() { return answer; }
    public void setAnswer(String answer) { this.answer = answer; }
    public List<Map<String, Object>> getRetrieverResources() { return retrieverResources; }
    public void setRetrieverResources(List<Map<String, Object>> retrieverResources) { this.retrieverResources = retrieverResources; }
    public String getCreatedAt() { return createdAt; }
    public void setCreatedAt(String createdAt) { this.createdAt = createdAt; }
}
