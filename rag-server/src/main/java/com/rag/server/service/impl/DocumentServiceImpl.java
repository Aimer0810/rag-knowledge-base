package com.rag.server.service.impl;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.rag.client.RagDocumentService;
import com.rag.common.exception.BusinessException;
import com.rag.common.exception.ErrorCode;
import com.rag.server.model.entity.Document;
import com.rag.server.model.entity.KnowledgeBase;
import com.rag.server.model.entity.User;
import com.rag.server.repository.DocumentRepository;
import com.rag.server.service.DocumentService;
import com.rag.server.service.KnowledgeBaseService;
import com.rag.server.service.UserService;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.util.List;
import java.util.Map;

@Service
public class DocumentServiceImpl implements DocumentService {

    private final DocumentRepository docRepository;
    private final RagDocumentService ragDocService;
    private final KnowledgeBaseService kbService;
    private final UserService userService;

    public DocumentServiceImpl(DocumentRepository docRepository,
                               RagDocumentService ragDocService,
                               KnowledgeBaseService kbService,
                               UserService userService) {
        this.docRepository = docRepository;
        this.ragDocService = ragDocService;
        this.kbService = kbService;
        this.userService = userService;
    }

    @Override
    public Document upload(Long kbId, MultipartFile file) {
        KnowledgeBase kb = kbService.getById(kbId);
        User uploader = userService.getCurrentUser();
        try {
            Map<String, Object> ingestResult = ragDocService.ingest(file.getBytes(), file.getOriginalFilename(), kbId);
            @SuppressWarnings("unchecked")
            List<String> vectorIds = (List<String>) ingestResult.get("vectorIds");
            String plainText = (String) ingestResult.get("text");
            Document doc = new Document();
            doc.setFilename(file.getOriginalFilename());
            doc.setFileType(getFileExtension(file.getOriginalFilename()));
            doc.setFileSize(file.getSize());
            doc.setVectorIds(new ObjectMapper().writeValueAsString(vectorIds));
            doc.setContentText(plainText);
            doc.setKnowledgeBase(kb);
            doc.setStatus("completed");
            doc.setUploadedBy(uploader);
            return docRepository.save(doc);
        } catch (IOException e) {
            throw new BusinessException(ErrorCode.INTERNAL_ERROR, "文件读取失败: " + e.getMessage());
        } catch (RuntimeException e) {
            throw new BusinessException(ErrorCode.INTERNAL_ERROR, "文档处理失败: " + e.getMessage());
        }
    }

    @Override
    public Document importFromUrl(Long kbId, String url, String title) {
        KnowledgeBase kb = kbService.getById(kbId);
        User uploader = userService.getCurrentUser();
        try {
            String docTitle = (title != null && !title.isEmpty()) ? title : url;
            Map<String, Object> ingestResult = ragDocService.ingestFromUrl(url, docTitle, kbId);
            @SuppressWarnings("unchecked")
            List<String> vectorIds = (List<String>) ingestResult.get("vectorIds");
            Long contentLength = (Long) ingestResult.get("contentLength");
            String plainText = (String) ingestResult.get("text");
            Document doc = new Document();
            doc.setFilename(docTitle);
            doc.setFileType("url");
            doc.setFileSize(contentLength != null ? contentLength : 0L);
            doc.setVectorIds(new ObjectMapper().writeValueAsString(vectorIds));
            doc.setContentText(plainText);
            doc.setKnowledgeBase(kb);
            doc.setStatus("completed");
            doc.setSourceUrl(url);
            doc.setUploadedBy(uploader);
            return docRepository.save(doc);
        } catch (JsonProcessingException e) {
            throw new BusinessException(ErrorCode.INTERNAL_ERROR, "序列化失败: " + e.getMessage());
        } catch (RuntimeException e) {
            throw new BusinessException(ErrorCode.INTERNAL_ERROR, "URL导入失败: " + e.getMessage());
        }
    }

    @Override
    public List<Document> listByKbId(Long kbId) {
        KnowledgeBase kb = kbService.getById(kbId);
        return docRepository.findByKnowledgeBase(kb);
    }

    @Override
    public Page<Document> listByKbIdPaged(Long kbId, int page, int size) {
        KnowledgeBase kb = kbService.getById(kbId);
        return docRepository.findByKnowledgeBase(kb, PageRequest.of(page, size));
    }

    @Override
    public Document getStatus(Long docId) {
        return docRepository.findById(docId)
            .orElseThrow(() -> new BusinessException(ErrorCode.NOT_FOUND, "文档不存在"));
    }

    @Override
    public void delete(Long docId) {
        Document doc = docRepository.findById(docId)
            .orElseThrow(() -> new BusinessException(ErrorCode.NOT_FOUND, "文档不存在"));
        if (doc.getVectorIds() != null) {
            try {
                ObjectMapper mapper = new ObjectMapper();
                List<String> ids = mapper.readValue(doc.getVectorIds(), List.class);
                for (String id : ids) ragDocService.removeVectors(id);
            } catch (Exception ignored) {}
        }
        docRepository.delete(doc);
    }

    private String getFileExtension(String filename) {
        int dot = filename.lastIndexOf('.');
        return dot > 0 ? filename.substring(dot + 1).toLowerCase() : "";
    }
}
