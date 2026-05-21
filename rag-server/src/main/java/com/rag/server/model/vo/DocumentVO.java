package com.rag.server.model.vo;

import com.rag.server.model.entity.Document;

public class DocumentVO {
    private Long id;
    private String filename;
    private String fileType;
    private Long fileSize;
    private String vectorIds;
    private Long kbId;
    private String status;
    private String sourceUrl;
    private String createdAt;

    public static DocumentVO from(Document doc) {
        DocumentVO vo = new DocumentVO();
        vo.id = doc.getId();
        vo.filename = doc.getFilename();
        vo.fileType = doc.getFileType();
        vo.fileSize = doc.getFileSize();
        vo.vectorIds = doc.getVectorIds();
        vo.kbId = doc.getKnowledgeBase() != null ? doc.getKnowledgeBase().getId() : null;
        vo.status = doc.getStatus();
        vo.sourceUrl = doc.getSourceUrl();
        vo.createdAt = doc.getCreatedAt().toString();
        return vo;
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public String getFilename() { return filename; }
    public void setFilename(String filename) { this.filename = filename; }
    public String getFileType() { return fileType; }
    public void setFileType(String fileType) { this.fileType = fileType; }
    public Long getFileSize() { return fileSize; }
    public void setFileSize(Long fileSize) { this.fileSize = fileSize; }
    public String getVectorIds() { return vectorIds; }
    public void setVectorIds(String vectorIds) { this.vectorIds = vectorIds; }
    public Long getKbId() { return kbId; }
    public void setKbId(Long kbId) { this.kbId = kbId; }
    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }
    public String getSourceUrl() { return sourceUrl; }
    public void setSourceUrl(String sourceUrl) { this.sourceUrl = sourceUrl; }
    public String getCreatedAt() { return createdAt; }
    public void setCreatedAt(String createdAt) { this.createdAt = createdAt; }
}
