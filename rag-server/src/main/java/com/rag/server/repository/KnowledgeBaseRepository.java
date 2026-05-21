package com.rag.server.repository;

import com.rag.server.model.entity.KnowledgeBase;
import com.rag.server.model.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface KnowledgeBaseRepository extends JpaRepository<KnowledgeBase, Long> {
    List<KnowledgeBase> findByOwner(User owner);
}
