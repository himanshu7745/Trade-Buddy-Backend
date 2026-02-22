package com.trading.service.implementation;

import com.trading.model.Order;
import com.trading.model.User;
import com.trading.model.Wallet;
import com.trading.repository.WalletRepository;
import com.trading.service.WalletService;
import com.trading.utils.OrderType;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.Optional;

@Service
public class WalletServiceImplementation implements WalletService {
    private final WalletRepository walletRepository;

    public WalletServiceImplementation(WalletRepository walletRepository) {
        this.walletRepository = walletRepository;
    }

    @Override
    public Wallet getUserWallet(User user) {
        Wallet wallet = walletRepository.findByUserId(user.getId());
        if (wallet == null) {
            wallet = new Wallet();
            wallet.setUser(user);
            walletRepository.save(wallet);
        }
        return wallet;
    }

    @Override
    public Wallet addBalance(Wallet wallet, Long amount) {
        BigDecimal balance = wallet.getBalance() == null ? BigDecimal.ZERO : wallet.getBalance();
        BigDecimal newBalance = balance.add(BigDecimal.valueOf(amount));
        wallet.setBalance(newBalance);
        return walletRepository.save(wallet);
    }

    @Override
    public Wallet findWalletById(Long id) throws Exception {
        Optional<Wallet> wallet = walletRepository.findById(id);
        return wallet.orElseThrow(() -> new Exception("Wallet Not found"));
    }

    @Override
    public Wallet walletToWalletTransfer(User sender, Wallet receiver, Long amount) throws Exception {
        Wallet senderWallet = getUserWallet(sender);
        if(senderWallet.getBalance() == null || senderWallet.getBalance().compareTo(BigDecimal.valueOf(amount)) < 0) {
            throw new Exception("Insufficient Balance");
        }
        if (receiver.getBalance() == null) {
            receiver.setBalance(BigDecimal.ZERO);
        }
        BigDecimal senderBalance = senderWallet.getBalance().subtract(BigDecimal.valueOf(amount));
        senderWallet.setBalance(senderBalance);
        walletRepository.save(senderWallet);

        BigDecimal receiverBalance = receiver.getBalance().add(BigDecimal.valueOf(amount));
        receiver.setBalance(receiverBalance);
        walletRepository.save(receiver);
        return senderWallet;
    }

    @Override
    public Wallet payOrderPayment(Order order, User user) throws Exception {
        Wallet senderWallet = getUserWallet(user);
        if (senderWallet.getBalance() == null) {
            senderWallet.setBalance(BigDecimal.ZERO);
        }
        if(order.getOrderType().equals(OrderType.BUY)){
            BigDecimal newBalance = senderWallet.getBalance().subtract(order.getPrice());
            if(newBalance.compareTo(BigDecimal.ZERO) < 0){
                throw new Exception("Insufficient funds for this order");
            }
            senderWallet.setBalance(newBalance);
        }
        if(order.getOrderType().equals(OrderType.SELL)){
            BigDecimal newBalance = senderWallet.getBalance().add(order.getPrice());
            senderWallet.setBalance(newBalance);
        }
        walletRepository.save(senderWallet);
        return senderWallet;
    }
}
