package com.trading.service;

import com.trading.dto.response.ChatbotResponse;
import com.trading.model.User;

public interface ChatbotService {
    ChatbotResponse generateResponse(User user, String message);
}
