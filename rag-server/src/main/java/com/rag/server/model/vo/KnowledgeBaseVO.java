package com.rag.server.model.vo;

import com.rag.server.model.entity.KnowledgeBase;

public class KnowledgeBaseVO {
    private Long id;
    private String name;
    private String description;
    private String collectionId;
    private Long ownerId;
    private String createdAt;

    public static KnowledgeBaseVO from(KnowledgeBase kb) {
        KnowledgeBaseVO vo = new KnowledgeBaseVO();
        vo.id = kb.getId();
        vo.name = kb.getName();
        vo.description = kb.getDescription();
        vo.collectionId = kb.getCollectionId();
        vo.ownerId = kb.getOwner() != null ? kb.getOwner().getId() : null;
        vo.createdAt = kb.getCreatedAt().toString();
        return vo;
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public String getName() { return name; }
    public void setName(String name) { this.name = name; }
    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }
    public String getCollectionId() { return collectionId; }
    public void setCollectionId(String collectionId) { this.collectionId = collectionId; }
    public Long getOwnerId() { return ownerId; }
    public void setOwnerId(Long ownerId) { this.ownerId = ownerId; }
    public String getCreatedAt() { return createdAt; }
    public void setCreatedAt(String createdAt) { this.createdAt = createdAt; }
}
