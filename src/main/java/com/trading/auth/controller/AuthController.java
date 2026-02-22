package com.trading.auth.controller;

import com.trading.dto.request.LoginRequest;
import com.trading.dto.request.RegisterRequest;
import com.trading.dto.response.RegisterResponse;
import com.trading.model.Watchlist;
import com.trading.service.AuthService;
import com.trading.service.WatchlistService;
import jakarta.mail.MessagingException;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/auth")
public class AuthController {

    @Autowired
    private AuthService authService;


    @PostMapping("/signup")
    public ResponseEntity<?> register(@Valid @RequestBody RegisterRequest request) {

        RegisterResponse response = authService.register(request);
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    @PostMapping("/login")
    public ResponseEntity<?> login(@Valid @RequestBody LoginRequest request) throws MessagingException {
        RegisterResponse response = authService.login(request);
        return ResponseEntity.status(HttpStatus.OK).body(response);
    }

    @GetMapping("/two-factor/otp/{otp}")
    public ResponseEntity<?> verifyOtp(@PathVariable String otp, @RequestParam String id) {
        RegisterResponse response = authService.verifyOtp(otp,id);
        return ResponseEntity.status(HttpStatus.OK).body(response);
    }


}
