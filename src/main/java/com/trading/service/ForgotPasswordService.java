package com.trading.service;

import com.trading.model.ForgotPasswordToken;
import com.trading.model.User;
import com.trading.utils.VerificationType;

public interface ForgotPasswordService {
    ForgotPasswordToken createToken(User user, String id, String otp, VerificationType verificationType, String sendTo);

    ForgotPasswordToken findById(String id);

    ForgotPasswordToken findByUser(Long userId);

    void deleteToken(ForgotPasswordToken token);

}
