package com.trading.controller;

import com.razorpay.RazorpayException;
import com.trading.dto.response.PaymentResponse;
import com.trading.model.*;
import com.trading.service.OrderService;
import com.trading.service.PaymentOrderService;
import com.trading.service.UserService;
import com.trading.service.WalletService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;

@RestController
@RequestMapping("/api/wallet")
public class WalletController {
    private final WalletService walletService;
    private final UserService userService;
    private final OrderService orderService;
    private final PaymentOrderService paymentOrderService;

    public WalletController(WalletService walletService, UserService userService, OrderService orderService, PaymentOrderService paymentOrderService) {
        this.walletService = walletService;
        this.userService = userService;
        this.orderService = orderService;
        this.paymentOrderService = paymentOrderService;
    }

    @GetMapping
    public ResponseEntity<Wallet>getUserWallet(
            @RequestHeader("Authorization") String jwt
    ) throws Exception {
        User user = userService.findByUserProfileByJwtToken(jwt);
        Wallet wallet = walletService.getUserWallet(user);
        return new ResponseEntity<>(wallet, HttpStatus.OK);
    }

    @PutMapping("/{walletId}/transfer")
    private ResponseEntity<Wallet> walletToWalletTransfer(
            @RequestHeader("Authorization") String jwt,
            @PathVariable Long walletId,
            @RequestBody WalletTransaction req
            ) throws Exception {
        User senderUser = userService.findByUserProfileByJwtToken(jwt);
        Wallet receiverWallet = walletService.findWalletById(walletId);
        Wallet wallet = walletService.walletToWalletTransfer(senderUser,receiverWallet, req.getAmount());
        return new ResponseEntity<>(wallet, HttpStatus.OK);
    }

    @PutMapping("/order/{orderId}/pay")
    private ResponseEntity<Wallet> payOrderPayment(
            @RequestHeader("Authorization") String jwt,
            @PathVariable Long orderId
    ) throws Exception {
        User senderUser = userService.findByUserProfileByJwtToken(jwt);
        Order order = orderService.getOrderById(orderId);
        Wallet wallet = walletService.payOrderPayment(order,senderUser);
        return new ResponseEntity<>(wallet, HttpStatus.OK);
    }

    @PutMapping("/deposit")
    private ResponseEntity<Wallet> addBalanceToWallet(
            @RequestHeader("Authorization") String jwt,
            @RequestParam(name = "order_id") Long orderId,
            @RequestParam(name = "payment_id") String paymentId
    ) throws Exception, RazorpayException {
        User senderUser = userService.findByUserProfileByJwtToken(jwt);
        Wallet wallet = walletService.getUserWallet(senderUser);

        PaymentOrder order = paymentOrderService.getPaymentOrderById(orderId);

        Boolean status = paymentOrderService.proceedPaymentOrder(order,paymentId);

        if(wallet.getBalance() == null){
            wallet.setBalance(BigDecimal.valueOf(0));
        }

        if (status) {
            wallet = walletService.addBalance(wallet,order.getAmount());
            return new ResponseEntity<>(wallet, HttpStatus.OK);
        }
        return new ResponseEntity<>(HttpStatus.BAD_REQUEST);
    }
}
