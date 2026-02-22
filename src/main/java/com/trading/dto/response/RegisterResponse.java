package com.trading.dto.response;

import com.trading.dto.UserDto;
import lombok.Data;

@Data
public class RegisterResponse {
    private String jwtToken;
    private Boolean status;
    private String message;
    private Boolean isTwoFactorAuth;
    private String session;
    private UserDto user;
}
