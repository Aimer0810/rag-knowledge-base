package com.rag.server.controller;

import com.rag.common.response.ApiResponse;
import com.rag.server.model.dto.KbCreateRequest;
import com.rag.server.model.entity.KnowledgeBase;
import com.rag.server.model.vo.KnowledgeBaseVO;
import com.rag.server.service.KnowledgeBaseService;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/knowledge-bases")
public class KnowledgeBaseController {

    private final KnowledgeBaseService kbService;

    public KnowledgeBaseController(KnowledgeBaseService kbService) {
        this.kbService = kbService;
    }

    @PostMapping
    public ApiResponse<KnowledgeBaseVO> create(@RequestBody KbCreateRequest request) {
        KnowledgeBase kb = kbService.create(request.getName(), request.getDescription());
        return ApiResponse.success(KnowledgeBaseVO.from(kb));
    }

    @GetMapping
    public ApiResponse<List<KnowledgeBaseVO>> list() {
        List<KnowledgeBaseVO> list = kbService.list().stream()
            .map(KnowledgeBaseVO::from).collect(Collectors.toList());
        return ApiResponse.success(list);
    }

    @GetMapping("/{id}")
    public ApiResponse<KnowledgeBaseVO> get(@PathVariable Long id) {
        return ApiResponse.success(KnowledgeBaseVO.from(kbService.getById(id)));
    }

    @PatchMapping("/{id}")
    public ApiResponse<KnowledgeBaseVO> update(@PathVariable Long id, @RequestBody KbCreateRequest request) {
        return ApiResponse.success(KnowledgeBaseVO.from(kbService.update(id, request.getName(), request.getDescription())));
    }

    @DeleteMapping("/{id}")
    public ApiResponse<Void> delete(@PathVariable Long id) {
        kbService.delete(id);
        return ApiResponse.success(null);
    }
}
