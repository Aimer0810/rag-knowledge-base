package com.rag.server.service;

import com.rag.server.model.entity.Document;
import org.springframework.data.domain.Page;
import org.springframework.web.multipart.MultipartFile;
import java.util.List;

public interface DocumentService {
    Document upload(Long kbId, MultipartFile file);
    Document importFromUrl(Long kbId, String url, String title);
    List<Document> listByKbId(Long kbId);
    Page<Document> listByKbIdPaged(Long kbId, int page, int size);
    Document getStatus(Long docId);
    void delete(Long docId);
}
