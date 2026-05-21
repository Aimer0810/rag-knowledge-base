package com.rag.server.repository;

import com.rag.server.model.entity.Conversation;
import com.rag.server.model.entity.User;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface ConversationRepository extends JpaRepository<Conversation, Long> {
    List<Conversation> findByUserOrderByCreatedAtDesc(User user);
    Page<Conversation> findByUserOrderByCreatedAtDesc(User user, Pageable pageable);
    List<Conversation> findByUserAndTitleContainingIgnoreCaseOrderByCreatedAtDesc(User user, String keyword);
    Page<Conversation> findByUserAndTitleContainingIgnoreCaseOrderByCreatedAtDesc(User user, String keyword, Pageable pageable);
}
