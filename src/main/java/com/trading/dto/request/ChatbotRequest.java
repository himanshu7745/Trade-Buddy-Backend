package com.trading.dto.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Data;

@Data
public class ChatbotRequest {
    @NotBlank(message = "message is required")
    @Size(max = 400, message = "message must be at most 400 characters")
    private String message;
}
