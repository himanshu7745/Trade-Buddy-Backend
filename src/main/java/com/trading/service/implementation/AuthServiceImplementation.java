package com.trading.service.implementation;

import com.trading.auth.config.JwtProvider;
import com.trading.auth.service.implementation.CustomerDetailService;
import com.trading.dto.UserDto;
import com.trading.dto.request.LoginRequest;
import com.trading.dto.request.RegisterRequest;
import com.trading.dto.response.RegisterResponse;
import com.trading.model.TwoFactorOTP;
import com.trading.model.User;
import com.trading.repository.UserRepository;
import com.trading.service.AuthService;
import com.trading.service.EmailService;
import com.trading.service.TwoFactorOtpService;
import com.trading.service.WatchlistService;
import com.trading.utils.OtpUtil;
import jakarta.mail.MessagingException;
import jakarta.transaction.Transactional;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Service;

@Service
@Transactional
public class AuthServiceImplementation  implements AuthService {

    private final UserRepository userRepository;

    private final CustomerDetailService customerDetailService;

    private final TwoFactorOtpService twoFactorOtpService;

    private final EmailService emailService;

    private final WatchlistService watchlistService;

    public AuthServiceImplementation(UserRepository userRepository, CustomerDetailService customerDetailService, TwoFactorOtpService twoFactorOtpService, EmailService emailService, WatchlistService watchlistService) {
        this.userRepository = userRepository;
        this.customerDetailService = customerDetailService;
        this.twoFactorOtpService = twoFactorOtpService;
        this.emailService = emailService;
        this.watchlistService = watchlistService;
    }

    @Override
    public RegisterResponse register(RegisterRequest request) {
        if (userRepository.existsByEmail(request.getEmail())){
            throw new IllegalArgumentException("Email already registered");
        }
        User user = new User();
        user.setEmail(request.getEmail());
        user.setFullName(request.getFullName());
        user.setPassword(request.getPassword());
        User savedUser = userRepository.save(user);

        UserDto userDto = new UserDto(
                user.getId(),
                user.getEmail(),
                user.getFullName(),
                user.getRole().name(),
                user.getTwoFactorAuth().getIsEnabled()
        );


        watchlistService.createWatchlist(savedUser);

        Authentication auth =
                new UsernamePasswordAuthenticationToken(
                        savedUser.getEmail(),
                        savedUser.getPassword()
                );

        SecurityContextHolder.getContext().setAuthentication(auth);

        String jwtToken = JwtProvider.generateToken(auth);

        RegisterResponse response = new RegisterResponse();
        response.setJwtToken(jwtToken);
        response.setStatus(true);
        response.setMessage("Successfully registered");
        response.setUser(userDto);
        return response;

    }

    @Override
    public RegisterResponse login(LoginRequest request) throws MessagingException {
        Authentication auth = authenticate(request.getEmail(),request.getPassword());
        SecurityContextHolder.getContext().setAuthentication(auth);
        String jwtToken = JwtProvider.generateToken(auth);

        User user = userRepository.findByEmail(request.getEmail());

        UserDto userDto = new UserDto(
                user.getId(),
                user.getEmail(),
                user.getFullName(),
                user.getRole().name(),
                user.getTwoFactorAuth().getIsEnabled()
        );

        if(user.getTwoFactorAuth().getIsEnabled()){
            RegisterResponse response = new RegisterResponse();
            response.setJwtToken(jwtToken);
            response.setStatus(true);
            response.setMessage("Two factor authentication has been enabled");
            response.setIsTwoFactorAuth(true);
            String otp = OtpUtil.generateOtp();
            TwoFactorOTP oldOtp = twoFactorOtpService.findByUser(user.getId());
            if (oldOtp != null) {
                twoFactorOtpService.deleteOtp(oldOtp);
            }
            TwoFactorOTP newOtp = twoFactorOtpService.createTwoFactorOTP(user,jwtToken,otp);

            emailService.sendOtp(user.getEmail(),otp);
            response.setSession(newOtp.getId());
            response.setUser(userDto);
            return response;
        }


        RegisterResponse response = new RegisterResponse();
        response.setJwtToken(jwtToken);
        response.setStatus(true);
        response.setMessage("Successfully logged in");
        response.setUser(userDto);
        return response;
    }

    @Override
    public RegisterResponse verifyOtp(String otp, String id) {
        TwoFactorOTP twoFactorOTP = twoFactorOtpService.findById(id);
        if(twoFactorOtpService.validateOtp(otp,twoFactorOTP)){
            RegisterResponse response = new RegisterResponse();
            response.setMessage("Two factor authentication has been verified");
            response.setIsTwoFactorAuth(true);
            response.setSession(twoFactorOTP.getId());
            response.setStatus(true);
            response.setJwtToken(twoFactorOTP.getJwtToken());
            return response;
        }
        throw new IllegalArgumentException("Invalid otp");
    }

    private Authentication authenticate(String email, String password) {

        UserDetails userDetails = customerDetailService.loadUserByUsername(email);

        if (userDetails == null) {
            throw new IllegalArgumentException("Invalid email");
        }
        if (!password.equals(userDetails.getPassword())) {
            throw new IllegalArgumentException("Invalid password");
        }

        return new UsernamePasswordAuthenticationToken(userDetails, password, userDetails.getAuthorities());

    }


}
