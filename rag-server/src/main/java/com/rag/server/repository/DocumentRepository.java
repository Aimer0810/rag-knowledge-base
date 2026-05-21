package com.rag.server.repository;

import com.rag.server.model.entity.Document;
import com.rag.server.model.entity.KnowledgeBase;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface DocumentRepository extends JpaRepository<Document, Long> {
    List<Document> findByKnowledgeBase(KnowledgeBase kb);
    Page<Document> findByKnowledgeBase(KnowledgeBase kb, Pageable pageable);
}
