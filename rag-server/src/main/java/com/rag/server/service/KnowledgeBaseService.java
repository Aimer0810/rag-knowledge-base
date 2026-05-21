package com.rag.server.service;

import com.rag.server.model.entity.KnowledgeBase;
import java.util.List;

public interface KnowledgeBaseService {
    KnowledgeBase create(String name, String description);
    KnowledgeBase update(Long id, String name, String description);
    List<KnowledgeBase> list();
    KnowledgeBase getById(Long id);
    void delete(Long id);
}
