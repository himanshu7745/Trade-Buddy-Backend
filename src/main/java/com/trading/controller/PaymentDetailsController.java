package com.trading.controller;

import com.trading.model.PaymentDetails;
import com.trading.model.User;
import com.trading.service.PaymentDetailsService;
import com.trading.service.UserService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api")
public class PaymentDetailsController {
    private final PaymentDetailsService paymentDetailsService;
    private final UserService userService;

    public PaymentDetailsController(PaymentDetailsService paymentDetailsService, UserService userService) {
        this.paymentDetailsService = paymentDetailsService;
        this.userService = userService;
    }

    @PostMapping("/payment-details")
    public ResponseEntity<PaymentDetails> addPaymentDetails(
            @RequestBody PaymentDetails req,
            @RequestHeader("Authorization") String jwt
    ) throws Exception {
        User user = userService.findByUserProfileByJwtToken(jwt);
        PaymentDetails details = paymentDetailsService.addPaymentDetails(user, req.getAccountNumber(),  req.getAccountHolderName(), req.getIfsc(), req.getBankName());
        return ResponseEntity.ok().body(details);
    }

    @GetMapping("/payment-details")
    public ResponseEntity<PaymentDetails> getUserPaymentDetails(@RequestHeader("Authorization") String jwt) throws Exception {
        User user = userService.findByUserProfileByJwtToken(jwt);
        PaymentDetails paymentDetails = paymentDetailsService.getUserPaymentDetails(user);
        return ResponseEntity.ok().body(paymentDetails);
    }
}
