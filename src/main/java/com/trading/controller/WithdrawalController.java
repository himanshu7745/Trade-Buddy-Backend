package com.trading.controller;

import com.trading.model.User;
import com.trading.model.Wallet;
import com.trading.model.WalletTransaction;
import com.trading.model.Withdrawal;
import com.trading.service.TransactionService;
import com.trading.service.UserService;
import com.trading.service.WalletService;
import com.trading.service.WithdrawalService;
import com.trading.utils.WalletTransactionType;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/withdrawal")
public class WithdrawalController {
    private final WithdrawalService withdrawalService;
    private final WalletService walletService;
    private final UserService userService;
    private final TransactionService transactionService;

    public WithdrawalController(WithdrawalService withdrawalService, WalletService walletService, UserService userService, TransactionService transactionService) {
        this.withdrawalService = withdrawalService;
        this.walletService = walletService;
        this.userService = userService;
        this.transactionService = transactionService;
    }

    @PostMapping("/{amount}")
    public ResponseEntity<Withdrawal> withdrawalRequest(
            @RequestHeader("Authorization") String jwt,
            @PathVariable("amount") Long amount
    ) throws Exception {
        User user = userService.findByUserProfileByJwtToken(jwt);
        Wallet wallet = walletService.getUserWallet(user);
        Withdrawal withdrawal = withdrawalService.requsetWithdrawal(user,amount);

        walletService.addBalance(wallet,-withdrawal.getAmount());
        WalletTransaction walletTransaction = transactionService.createTransaction(
                wallet,
                WalletTransactionType.WITHDRAWAL,null,
                "bank account withdrawal",
                withdrawal.getAmount()
        );
        return ResponseEntity.ok(withdrawal);
    }

    @PatchMapping("/admin/{id}/proceed/{accept}")
    public ResponseEntity<Withdrawal> proceedWithdrawal(
            @PathVariable Long id,
            @PathVariable boolean accept,
            @RequestHeader("Authorization") String jwt
    ) throws Exception {
        User user = userService.findByUserProfileByJwtToken(jwt);
        Withdrawal withdrawal = withdrawalService.processWithdrawal(id,accept);

        Wallet userWallet = walletService.getUserWallet(user);

        if(!accept){
            walletService.addBalance(userWallet,withdrawal.getAmount());
        }
        return new ResponseEntity<>(withdrawal,HttpStatus.OK);
    }

    @GetMapping("/history")
    public List<Withdrawal> getAllWithdrawalsHistory(
            @RequestHeader("Authorization") String jwt
    ) throws Exception {
        User user = userService.findByUserProfileByJwtToken(jwt);
        List<Withdrawal> withdrawal = withdrawalService.getUserWithdrawalsHistory(user);
        return new ResponseEntity<>(withdrawal, HttpStatus.OK).getBody();
    }

    @GetMapping("/admin")
    public List<Withdrawal> getAllWithdrawalsRequest(){
        List<Withdrawal> withdrawalList = withdrawalService.getAllWithdrawalsRequest();
        return new ResponseEntity<>(withdrawalList, HttpStatus.OK).getBody();
    }


}
