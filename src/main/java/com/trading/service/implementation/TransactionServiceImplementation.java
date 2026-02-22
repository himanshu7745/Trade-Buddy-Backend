package com.trading.service.implementation;

import com.trading.model.Wallet;
import com.trading.model.WalletTransaction;
import com.trading.repository.WalletTransactionRepository;
import com.trading.service.TransactionService;
import com.trading.utils.WalletTransactionType;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class TransactionServiceImplementation implements TransactionService {
    private final WalletTransactionRepository walletTransactionRepository;

    public TransactionServiceImplementation(WalletTransactionRepository walletTransactionRepository) {
        this.walletTransactionRepository = walletTransactionRepository;
    }

    @Override
    public List<WalletTransaction> getTransactionByWallet(Wallet wallet) {
        return walletTransactionRepository.findByWallet(wallet);
    }

    @Override
    public WalletTransaction createTransaction(Wallet wallet, WalletTransactionType type, String transferId, String purpose, Long amount) {
        WalletTransaction walletTransaction = new WalletTransaction();
        walletTransaction.setWallet(wallet);
        walletTransaction.setType(type);
        walletTransaction.setTransferId(transferId);
        walletTransaction.setPurpose(purpose);
        walletTransaction.setAmount(amount);
        return walletTransactionRepository.save(walletTransaction);
    }
}
