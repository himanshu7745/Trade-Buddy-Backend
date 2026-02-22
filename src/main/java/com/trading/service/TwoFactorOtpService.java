package com.trading.service;

import com.trading.model.TwoFactorOTP;
import com.trading.model.User;

public interface TwoFactorOtpService {

    TwoFactorOTP createTwoFactorOTP(User user, String jwtToken, String otp);

    TwoFactorOTP findByUser(Long userId);

    TwoFactorOTP findById(String id);

    boolean validateOtp(String otp, TwoFactorOTP twoFactorOTP);

    void deleteOtp(TwoFactorOTP twoFactorOTP);



}
