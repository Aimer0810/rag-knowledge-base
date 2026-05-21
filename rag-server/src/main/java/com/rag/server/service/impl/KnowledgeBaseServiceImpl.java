package com.rag.server.service.impl;

import com.rag.common.exception.BusinessException;
import com.rag.common.exception.ErrorCode;
import com.rag.server.model.entity.KnowledgeBase;
import com.rag.server.model.entity.User;
import com.rag.server.repository.DocumentRepository;
import com.rag.server.repository.KnowledgeBaseRepository;
import com.rag.server.service.KnowledgeBaseService;
import com.rag.server.service.UserService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class KnowledgeBaseServiceImpl implements KnowledgeBaseService {

    private final KnowledgeBaseRepository kbRepository;
    private final DocumentRepository docRepository;
    private final UserService userService;

    public KnowledgeBaseServiceImpl(KnowledgeBaseRepository kbRepository,
                                    DocumentRepository docRepository,
                                    UserService userService) {
        this.kbRepository = kbRepository;
        this.docRepository = docRepository;
        this.userService = userService;
    }

    @Override
    public KnowledgeBase create(String name, String description) {
        User owner = userService.getCurrentUser();
        KnowledgeBase kb = new KnowledgeBase();
        kb.setName(name);
        kb.setDescription(description);
        kb.setCollectionId("kb-" + System.currentTimeMillis());
        kb.setOwner(owner);
        return kbRepository.save(kb);
    }

    @Override
    public KnowledgeBase update(Long id, String name, String description) {
        KnowledgeBase kb = getById(id);
        kb.setName(name != null ? name : kb.getName());
        kb.setDescription(description != null ? description : kb.getDescription());
        return kbRepository.save(kb);
    }

    @Override
    public List<KnowledgeBase> list() {
        return kbRepository.findByOwner(userService.getCurrentUser());
    }

    @Override
    public KnowledgeBase getById(Long id) {
        return kbRepository.findById(id)
            .orElseThrow(() -> new BusinessException(ErrorCode.NOT_FOUND, "知识库不存在"));
    }

    @Override
    @Transactional
    public void delete(Long id) {
        KnowledgeBase kb = getById(id);
        docRepository.deleteAll(docRepository.findByKnowledgeBase(kb));
        kbRepository.delete(kb);
    }
}
