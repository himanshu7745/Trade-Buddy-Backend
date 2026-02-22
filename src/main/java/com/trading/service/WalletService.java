package com.trading.service;

import com.trading.model.Order;
import com.trading.model.User;
import com.trading.model.Wallet;

import java.math.BigDecimal;

public interface WalletService {

    Wallet getUserWallet(User user);

    Wallet addBalance(Wallet wallet, Long amount);

    Wallet findWalletById(Long id) throws Exception;

    Wallet walletToWalletTransfer(User sender, Wallet receiver, Long amount) throws Exception;

    Wallet payOrderPayment(Order order, User user) throws Exception;
}
