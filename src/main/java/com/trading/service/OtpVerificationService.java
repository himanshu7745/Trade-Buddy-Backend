package com.trading.service;

import com.trading.model.OtpVerification;
import com.trading.model.User;
import com.trading.utils.VerificationType;

public interface OtpVerificationService {

    OtpVerification sendOtpVerification(User user, VerificationType verificationType);

    OtpVerification getOtpVerificationById(Long id);

    OtpVerification getOtpVerificationByUserId(Long userId);

    void deleteOtpVerificationById(OtpVerification otpVerification);
}
