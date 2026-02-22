package com.trading.service.implementation;

import com.trading.model.ForgotPasswordToken;
import com.trading.model.User;
import com.trading.repository.ForgotPasswordRepository;
import com.trading.service.ForgotPasswordService;
import com.trading.utils.VerificationType;
import org.springframework.stereotype.Service;

import java.util.Optional;

@Service
public class ForgotPasswordServiceImplementation implements ForgotPasswordService {

    private final ForgotPasswordRepository passwordRepository;

    public ForgotPasswordServiceImplementation(ForgotPasswordRepository passwordRepository) {
        this.passwordRepository = passwordRepository;
    }

    @Override
    public ForgotPasswordToken createToken(User user, String id, String otp, VerificationType verificationType, String sendTo) {
        ForgotPasswordToken token = new ForgotPasswordToken();
        token.setUser(user);
        token.setSendTo(sendTo);
        token.setVerificationType(verificationType);
        token.setOtp(otp);
        token.setId(id);
        return passwordRepository.save(token);
    }

    @Override
    public ForgotPasswordToken findById(String id) {
        Optional<ForgotPasswordToken> token = passwordRepository.findById(id);
        return token.orElse(null);
    }

    @Override
    public ForgotPasswordToken findByUser(Long userId) {

        return passwordRepository.findByUserId(userId);
    }

    @Override
    public void deleteToken(ForgotPasswordToken token) {
        passwordRepository.delete(token);
    }
}
