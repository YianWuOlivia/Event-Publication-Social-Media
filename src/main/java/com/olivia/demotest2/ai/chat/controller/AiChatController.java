package com.olivia.demotest2.ai.chat.controller;

import com.olivia.demotest2.ai.chat.common.ChatRequest;
import com.olivia.demotest2.ai.chat.service.ChatHistoryService;
import jakarta.servlet.http.HttpServletRequest;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.method.annotation.SseEmitter;

@RestController
@RequestMapping("/ai")
@RequiredArgsConstructor
public class AiChatController {

    private final ChatHistoryService chatHistoryService;

    @PostMapping("/chat")
    public SseEmitter chat(@RequestBody ChatRequest chatRequest, HttpServletRequest request) {
        request.setAttribute(org.apache.catalina.Globals.ASYNC_SUPPORTED_ATTR, true);
        return chatHistoryService.chatSse(chatRequest, chatRequest.historyMessageId());
    }

}
