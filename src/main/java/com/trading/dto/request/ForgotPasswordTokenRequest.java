package com.trading.dto.request;

import com.trading.utils.VerificationType;
import lombok.Data;

@Data
public class ForgotPasswordTokenRequest {
    private String email;
    private VerificationType verificationType;
}
