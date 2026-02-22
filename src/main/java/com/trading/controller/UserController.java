package com.trading.controller;

import com.trading.dto.request.ForgotPasswordTokenRequest;
import com.trading.dto.request.ResetPasswordRequest;
import com.trading.dto.response.ApiResponse;
import com.trading.dto.response.AuthResponse;
import com.trading.model.ForgotPasswordToken;
import com.trading.model.OtpVerification;
import com.trading.model.User;
import com.trading.service.EmailService;
import com.trading.service.ForgotPasswordService;
import com.trading.service.OtpVerificationService;
import com.trading.service.UserService;
import com.trading.utils.OtpUtil;
import com.trading.utils.VerificationType;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.UUID;

@RestController
public class UserController {
    private final UserService userService;
    private final EmailService emailService;
    private final OtpVerificationService otpVerificationService;
    private final ForgotPasswordService forgotPasswordService;

    public UserController(UserService userService, EmailService emailService, OtpVerificationService otpVerificationService, ForgotPasswordService forgotPasswordService) {
        this.userService = userService;
        this.emailService = emailService;
        this.otpVerificationService = otpVerificationService;
        this.forgotPasswordService = forgotPasswordService;
    }

    @GetMapping("/api/users/profile")
    public ResponseEntity<?>getUserProfile(@RequestHeader("Authorization")  String jwtToken) throws Exception {

        User user = userService.findByUserProfileByJwtToken(jwtToken);
        return ResponseEntity.status(HttpStatus.OK).body(user);
    }

    @PostMapping("/api/users/verification/{verificationType}/send-otp")
    public ResponseEntity<?>sendVerificationOtp(
            @RequestHeader("Authorization")  String jwtToken,
            @PathVariable VerificationType verificationType
    ) throws Exception {

        User user = userService.findByUserProfileByJwtToken(jwtToken);

        OtpVerification verification = otpVerificationService.getOtpVerificationByUserId(user.getId());

        if (verification == null) {
            verification = otpVerificationService.sendOtpVerification(user, verificationType);
        }

        if(verificationType.equals(VerificationType.EMAIL)) {
            emailService.sendOtp(user.getEmail(),  verification.getOtp());

        }
        return new ResponseEntity<>("verification otp sent successfully", HttpStatus.OK);
    }


    @PatchMapping("/api/users/enable-two-factor/verify-otp/{otp}")
    public ResponseEntity<?>enableTwoFactorAuth(
            @RequestHeader("Authorization") String jwtToken,
            @PathVariable String otp
    ) throws Exception {

        User user = userService.findByUserProfileByJwtToken(jwtToken);
        OtpVerification otpVerification = otpVerificationService.getOtpVerificationByUserId(user.getId());
        String sendTo = otpVerification.getVerificationType().equals(VerificationType.EMAIL)?
                otpVerification.getEmail():otpVerification.getMobile();

        boolean isVerified = otpVerification.getOtp().equals(otp);

        if(isVerified) {
            User updatedUser = userService.enableTwoFactorAuth(otpVerification.getVerificationType(),sendTo,user);
            otpVerificationService.deleteOtpVerificationById(otpVerification);
            return new ResponseEntity<>(updatedUser,HttpStatus.OK);
        }
        throw  new Exception("Invalid otp");
    }

    @PostMapping("/auth/users/reset-password/send-otp")
    public ResponseEntity<?>sendForgotPasswordOtp(
            @RequestBody ForgotPasswordTokenRequest request
    ) throws Exception {
        User user = userService.findByEmail(request.getEmail());
        String otp = OtpUtil.generateOtp();
        UUID uuid = UUID.randomUUID();
        String id = uuid.toString();

        ForgotPasswordToken token = forgotPasswordService.findByUser(user.getId());

        if(token == null) {
            token = forgotPasswordService.createToken(user,id,otp,request.getVerificationType(),request.getEmail());
        }

        if(request.getVerificationType().equals(VerificationType.EMAIL)) {
            emailService.sendOtp(user.getEmail(),  token.getOtp());
        }

        AuthResponse response = new AuthResponse();
        response.setSession(token.getOtp());
        response.setMessage("Forgot Password otp sent Successfully");

        return new ResponseEntity<>(response, HttpStatus.OK);
    }

    @PatchMapping("/auth/users/reset-password/verify-otp")
    public ResponseEntity<?>resetPassword(
            @RequestHeader("Authorization") String jwtToken,
            @RequestBody ResetPasswordRequest request,
            @RequestParam String id
    ) throws Exception {

        ForgotPasswordToken forgotPasswordToken = forgotPasswordService.findById(id);

        boolean isVerified = forgotPasswordToken.getOtp().equals(request.getOtp());

        if(isVerified) {
            userService.updatePassword(forgotPasswordToken.getUser(),request.getPassword());
            ApiResponse apiResponse = new ApiResponse();
            apiResponse.setMessage("Reset Password Successfully");
            return new ResponseEntity<>(apiResponse,HttpStatus.OK);
        }
        throw  new Exception("Invalid otp");
    }

}
