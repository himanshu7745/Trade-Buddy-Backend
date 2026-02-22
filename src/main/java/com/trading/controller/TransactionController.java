package com.trading.controller;

import com.trading.model.User;
import com.trading.model.Wallet;
import com.trading.model.WalletTransaction;
import com.trading.service.TransactionService;
import com.trading.service.UserService;
import com.trading.service.WalletService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController

public class TransactionController {

    private final UserService userService;
    private final WalletService walletService;
    private final TransactionService transactionService;

    public TransactionController(UserService userService, WalletService walletService, TransactionService transactionService) {
        this.userService = userService;
        this.walletService = walletService;
        this.transactionService = transactionService;
    }

    @GetMapping("/api/transactions")
    public ResponseEntity<List<WalletTransaction>> getUserWalletTransactions(
            @RequestHeader("Authorization") String jwt
    ) throws Exception {
        User user = userService.findByUserProfileByJwtToken(jwt);
        Wallet wallet = walletService.getUserWallet(user);

        List<WalletTransaction> transactionList = transactionService.getTransactionByWallet(wallet);
        return ResponseEntity.ok(transactionList);
    }
}
