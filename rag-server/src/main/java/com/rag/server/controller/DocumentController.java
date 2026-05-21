package com.rag.server.controller;

import com.rag.common.response.ApiResponse;
import com.rag.server.model.entity.Document;
import com.rag.server.model.vo.DocumentVO;
import com.rag.server.service.DocumentService;
import org.springframework.data.domain.Page;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api")
public class DocumentController {

    private final DocumentService docService;

    public DocumentController(DocumentService docService) {
        this.docService = docService;
    }

    @PostMapping("/knowledge-bases/{kbId}/documents")
    public ApiResponse<DocumentVO> upload(@PathVariable Long kbId,
                                          @RequestParam("file") MultipartFile file) {
        Document doc = docService.upload(kbId, file);
        return ApiResponse.success(DocumentVO.from(doc));
    }

    @PostMapping("/knowledge-bases/{kbId}/documents/url")
    public ApiResponse<DocumentVO> importFromUrl(@PathVariable Long kbId,
                                                 @RequestBody Map<String, String> body) {
        String url = body.get("url");
        String title = body.getOrDefault("title", "");
        if (url == null || url.isBlank()) {
            throw new com.rag.common.exception.BusinessException(
                com.rag.common.exception.ErrorCode.BAD_REQUEST, "URL不能为空");
        }
        Document doc = docService.importFromUrl(kbId, url.trim(), title.trim());
        return ApiResponse.success(DocumentVO.from(doc));
    }

    @GetMapping("/knowledge-bases/{kbId}/documents")
    public ApiResponse<Map<String, Object>> list(@PathVariable Long kbId,
                                                  @RequestParam(defaultValue = "0") int page,
                                                  @RequestParam(defaultValue = "20") int size) {
        Page<Document> docPage = docService.listByKbIdPaged(kbId, page, size);
        List<DocumentVO> items = docPage.getContent().stream()
            .map(DocumentVO::from).collect(Collectors.toList());
        Map<String, Object> result = new LinkedHashMap<>();
        result.put("items", items);
        result.put("total", docPage.getTotalElements());
        result.put("page", page);
        result.put("size", size);
        return ApiResponse.success(result);
    }

    @GetMapping("/documents/{id}/status")
    public ApiResponse<DocumentVO> status(@PathVariable Long id) {
        return ApiResponse.success(DocumentVO.from(docService.getStatus(id)));
    }

    @GetMapping("/documents/{id}/content")
    public ApiResponse<Map<String, Object>> getContent(@PathVariable Long id) {
        Document doc = docService.getStatus(id);
        Map<String, Object> content = new LinkedHashMap<>();
        content.put("filename", doc.getFilename());
        content.put("fileType", doc.getFileType());
        content.put("text", doc.getContentText() != null ? doc.getContentText() : "");
        content.put("sourceUrl", doc.getSourceUrl());
        return ApiResponse.success(content);
    }

    @DeleteMapping("/documents/{id}")
    public ApiResponse<Void> delete(@PathVariable Long id) {
        docService.delete(id);
        return ApiResponse.success(null);
    }
}
