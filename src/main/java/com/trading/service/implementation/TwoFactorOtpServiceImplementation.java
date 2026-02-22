package com.trading.service.implementation;

import com.trading.model.TwoFactorOTP;
import com.trading.model.User;
import com.trading.repository.TwoFactorOtpRepository;
import com.trading.service.TwoFactorOtpService;
import jakarta.transaction.Transactional;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Optional;
import java.util.UUID;

@Service
@Transactional
public class TwoFactorOtpServiceImplementation implements TwoFactorOtpService {

    @Autowired
    private TwoFactorOtpRepository twoFactorOtpRepository;

    @Override
    public TwoFactorOTP createTwoFactorOTP(User user, String jwtToken, String otp) {
        UUID uuid = UUID.randomUUID();
        String id = uuid.toString();
        TwoFactorOTP twoFactorOTP = new TwoFactorOTP();
        twoFactorOTP.setId(id);
        twoFactorOTP.setUser(user);
        twoFactorOTP.setJwtToken(jwtToken);
        twoFactorOTP.setOtp(otp);

        return twoFactorOtpRepository.save(twoFactorOTP);
    }

    @Override
    public TwoFactorOTP findByUser(Long userId) {
        return twoFactorOtpRepository.findByUserId(userId);
    }

    @Override
    public TwoFactorOTP findById(String id) {
        Optional<TwoFactorOTP> twoFactorOTP = twoFactorOtpRepository.findById(id);
        return twoFactorOTP.orElse(null);
    }

    @Override
    public boolean validateOtp(String otp, TwoFactorOTP twoFactorOTP) {
        return twoFactorOTP.getOtp().equals(otp);
    }

    @Override
    public void deleteOtp(TwoFactorOTP twoFactorOTP) {
        twoFactorOtpRepository.delete(twoFactorOTP);
    }
}
