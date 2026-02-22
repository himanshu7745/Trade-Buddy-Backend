package com.trading.dto.response;

import lombok.Data;

import java.util.List;

@Data
public class ChatbotResponse {
    private String reply;
    private List<String> suggestions;
}
