package com.trading.service.implementation;

import com.trading.model.OtpVerification;
import com.trading.model.User;
import com.trading.repository.OtpVerificationRepository;
import com.trading.service.EmailService;
import com.trading.service.OtpVerificationService;
import com.trading.utils.OtpUtil;
import com.trading.utils.VerificationType;
import jakarta.persistence.EntityNotFoundException;
import jakarta.transaction.Transactional;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Optional;

@Service
@Transactional
public class OtpVerificationServiceImplementation implements OtpVerificationService {

    private final OtpVerificationRepository otpVerificationRepository;
    private final EmailService emailService;

    public OtpVerificationServiceImplementation(OtpVerificationRepository otpVerificationRepository, EmailService emailService) {
        this.otpVerificationRepository = otpVerificationRepository;
        this.emailService = emailService;
    }

    @Override
    public OtpVerification sendOtpVerification(User user, VerificationType verificationType) {
        OtpVerification otpVerification1 = new OtpVerification();
        otpVerification1.setOtp(OtpUtil.generateOtp());
        otpVerification1.setVerificationType(verificationType);
        otpVerification1.setUser(user);

        return otpVerificationRepository.save(otpVerification1);
    }

    @Override
    public OtpVerification getOtpVerificationById(Long id) {
        Optional<OtpVerification> otpVerification = otpVerificationRepository.findById(id);
        if (otpVerification.isPresent()) {
            return otpVerification.get();
        }
        throw new EntityNotFoundException("Otp verification with id " + id + " not found");
    }

    @Override
    public OtpVerification getOtpVerificationByUserId(Long userId) {
        return otpVerificationRepository.findByUserId(userId);
    }

    @Override
    public void deleteOtpVerificationById(OtpVerification otpVerification) {
        otpVerificationRepository.delete(otpVerification);
    }
}
