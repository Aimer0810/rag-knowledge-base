package com.rag.server.model.vo;

import com.rag.server.model.entity.Conversation;

public class ConversationVO {
    private Long id;
    private String title;
    private String createdAt;

    public static ConversationVO from(Conversation conv) {
        ConversationVO vo = new ConversationVO();
        vo.id = conv.getId();
        vo.title = conv.getTitle();
        vo.createdAt = conv.getCreatedAt().toString();
        return vo;
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public String getTitle() { return title; }
    public void setTitle(String title) { this.title = title; }
    public String getCreatedAt() { return createdAt; }
    public void setCreatedAt(String createdAt) { this.createdAt = createdAt; }
}
