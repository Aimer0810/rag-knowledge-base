package com.rag.server.controller;

import com.rag.common.response.ApiResponse;
import com.rag.server.model.entity.User;
import com.rag.server.repository.*;
import com.rag.server.service.UserService;
import org.springframework.web.bind.annotation.*;

import java.util.LinkedHashMap;
import java.util.Map;

@RestController
@RequestMapping("/api/dashboard")
public class DashboardController {

    private final KnowledgeBaseRepository kbRepo;
    private final DocumentRepository docRepo;
    private final ConversationRepository convRepo;
    private final UserService userService;

    public DashboardController(KnowledgeBaseRepository kbRepo,
                               DocumentRepository docRepo,
                               ConversationRepository convRepo,
                               UserService userService) {
        this.kbRepo = kbRepo;
        this.docRepo = docRepo;
        this.convRepo = convRepo;
        this.userService = userService;
    }

    @GetMapping("/stats")
    public ApiResponse<Map<String, Object>> stats() {
        User user = userService.getCurrentUser();
        Map<String, Object> data = new LinkedHashMap<>();
        data.put("kbCount", kbRepo.findByOwner(user).size());
        data.put("docCount", docRepo.count());
        data.put("convCount", convRepo.findByUserOrderByCreatedAtDesc(user).size());
        return ApiResponse.success(data);
    }
}
