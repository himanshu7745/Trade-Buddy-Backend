package com.trading.controller;

import com.trading.dto.response.PaymentResponse;
import com.trading.model.PaymentOrder;
import com.trading.model.User;
import com.trading.service.PaymentOrderService;
import com.trading.service.UserService;
import com.trading.utils.PaymentMethod;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;

@RestController
@RequestMapping("/api")
public class PaymentController {
    private final PaymentOrderService paymentOrderService;
    private final UserService userService;

    public PaymentController(PaymentOrderService paymentOrderService, UserService userService) {
        this.paymentOrderService = paymentOrderService;
        this.userService = userService;
    }

    @PostMapping("/payment/{paymentMethod}/amount/{amount}")
    public ResponseEntity<PaymentResponse> paymentHandler(
            @PathVariable PaymentMethod paymentMethod,
            @PathVariable Long amount,
            @RequestHeader("Authorization") String jwt
    ) throws Exception {
        User user = userService.findByUserProfileByJwtToken(jwt);
        PaymentOrder order = paymentOrderService.createOrder(user,amount,paymentMethod);
        PaymentResponse res;
        if(paymentMethod.equals(PaymentMethod.RAZORPAY)){
            res = paymentOrderService.createRazorpayPaymentLink(user,amount,order.getId());
        } else {
            res = paymentOrderService.createStripePaymentLink(user,amount,order.getId());
        }
        return ResponseEntity.ok(res);
    }


}
