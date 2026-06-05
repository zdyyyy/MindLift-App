package com.mindlift.controller;

import com.mindlift.dto.ChatDtos;
import com.mindlift.service.ChatService;
import jakarta.validation.Valid;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/chat")
public class ChatController {

    private final ChatService chatService;

    public ChatController(ChatService chatService) {
        this.chatService = chatService;
    }

    @GetMapping("/history")
    public ChatDtos.HistoryResponse history(@AuthenticationPrincipal UserDetails user) {
        return chatService.history(user.getUsername());
    }

    @PostMapping
    public ChatDtos.SendResponse send(
            @AuthenticationPrincipal UserDetails user,
            @Valid @RequestBody ChatDtos.SendRequest request
    ) throws Exception {
        return chatService.send(user.getUsername(), request);
    }
}
