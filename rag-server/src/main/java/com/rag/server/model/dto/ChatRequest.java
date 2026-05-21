package com.rag.server.model.dto;

import java.util.List;

public class ChatRequest {
    private String question;
    private String conversationId;
    private List<Long> kbIds;

    public String getQuestion() { return question; }
    public void setQuestion(String question) { this.question = question; }
    public String getConversationId() { return conversationId; }
    public void setConversationId(String conversationId) { this.conversationId = conversationId; }
    public List<Long> getKbIds() { return kbIds; }
    public void setKbIds(List<Long> kbIds) { this.kbIds = kbIds; }
}
