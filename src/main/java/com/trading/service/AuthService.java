package com.trading.service;

import com.trading.dto.request.LoginRequest;
import com.trading.dto.request.RegisterRequest;
import com.trading.dto.response.RegisterResponse;
import jakarta.mail.MessagingException;
import jakarta.validation.Valid;

public interface AuthService {

    RegisterResponse register(@Valid RegisterRequest registerRequest);

    RegisterResponse login(@Valid LoginRequest request) throws MessagingException;

    RegisterResponse verifyOtp(String otp, String id);
}
