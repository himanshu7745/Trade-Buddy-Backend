package com.trading.service;

import jakarta.mail.MessagingException;

public interface EmailService {
    public void sendOtp(String email, String otp) throws MessagingException;
}
