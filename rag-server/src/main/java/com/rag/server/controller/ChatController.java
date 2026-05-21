package com.rag.server.controller;

import com.rag.common.response.ApiResponse;
import com.rag.server.model.dto.ChatRequest;
import com.rag.server.model.entity.Conversation;
import com.rag.server.model.vo.ConversationVO;
import com.rag.server.model.vo.MessageVO;
import com.rag.server.service.ChatService;
import org.springframework.data.domain.Page;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.method.annotation.SseEmitter;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/chat")
public class ChatController {

    private final ChatService chatService;

    public ChatController(ChatService chatService) {
        this.chatService = chatService;
    }

    @PostMapping(value = "/messages", produces = MediaType.TEXT_EVENT_STREAM_VALUE)
    public SseEmitter sendMessage(@RequestBody ChatRequest request) {
        return chatService.sendMessage(request.getQuestion(), request.getConversationId(), request.getKbIds());
    }

    @GetMapping("/conversations")
    public ApiResponse<Map<String, Object>> listConversations(
            @RequestParam(required = false) String keyword,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "50") int size) {
        Page<Conversation> convPage;
        if (keyword != null && !keyword.isEmpty()) {
            convPage = chatService.searchConversationsPaged(keyword, page, size);
        } else {
            convPage = chatService.listConversationsPaged(page, size);
        }
        List<ConversationVO> items = convPage.getContent().stream()
            .map(ConversationVO::from).collect(Collectors.toList());
        Map<String, Object> result = new LinkedHashMap<>();
        result.put("items", items);
        result.put("total", convPage.getTotalElements());
        result.put("page", page);
        result.put("size", size);
        return ApiResponse.success(result);
    }

    @GetMapping("/conversations/{id}")
    public ApiResponse<List<MessageVO>> getMessages(@PathVariable Long id) {
        List<MessageVO> list = chatService.getConversationMessages(id).stream()
            .map(MessageVO::from).collect(Collectors.toList());
        return ApiResponse.success(list);
    }

    @DeleteMapping("/conversations/{id}")
    public ApiResponse<Void> deleteConversation(@PathVariable Long id) {
        chatService.deleteConversation(id);
        return ApiResponse.success(null);
    }
}
