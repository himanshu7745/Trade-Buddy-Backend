package com.trading.service;

import com.trading.model.Wallet;
import com.trading.model.WalletTransaction;
import com.trading.utils.WalletTransactionType;

import java.util.List;

public interface TransactionService {
    List<WalletTransaction> getTransactionByWallet(Wallet wallet);

    WalletTransaction createTransaction(Wallet wallet, WalletTransactionType type,String transferId, String purpose, Long amount);
}
