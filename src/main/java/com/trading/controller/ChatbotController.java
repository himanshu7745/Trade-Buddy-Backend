package com.trading.controller;

import com.trading.dto.request.ChatbotRequest;
import com.trading.dto.response.ChatbotResponse;
import com.trading.model.User;
import com.trading.service.ChatbotService;
import com.trading.service.UserService;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/chatbot")
public class ChatbotController {
    private final ChatbotService chatbotService;
    private final UserService userService;

    public ChatbotController(ChatbotService chatbotService, UserService userService) {
        this.chatbotService = chatbotService;
        this.userService = userService;
    }

    @PostMapping("/ask")
    public ResponseEntity<ChatbotResponse> askQuestion(
            @RequestHeader("Authorization") String jwt,
            @Valid @RequestBody ChatbotRequest request
    ) throws Exception {
        User user = userService.findByUserProfileByJwtToken(jwt);
        ChatbotResponse response = chatbotService.generateResponse(user, request.getMessage());
        return ResponseEntity.ok(response);
    }
}
