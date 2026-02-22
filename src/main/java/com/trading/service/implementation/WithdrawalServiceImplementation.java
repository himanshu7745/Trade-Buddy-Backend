package com.trading.service.implementation;

import com.trading.model.User;
import com.trading.model.Withdrawal;
import com.trading.repository.WithdrawalRepository;
import com.trading.service.WithdrawalService;
import com.trading.utils.WithdrawalStatus;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Service
public class WithdrawalServiceImplementation implements WithdrawalService {

    private final WithdrawalRepository withdrawalRepository;

    public WithdrawalServiceImplementation(WithdrawalRepository withdrawalRepository) {
        this.withdrawalRepository = withdrawalRepository;
    }

    @Override
    public Withdrawal requsetWithdrawal(User user, Long amount) {
        if (amount == null || amount <= 0) {
            throw new RuntimeException("Withdrawal amount must be greater than 0");
        }
        Withdrawal withdrawal = new Withdrawal();
        withdrawal.setUser(user);
        withdrawal.setAmount(amount);
        withdrawal.setStatus(WithdrawalStatus.PENDING);
        return withdrawalRepository.save(withdrawal);
    }

    @Override
    public Withdrawal processWithdrawal(Long withdrawalId, boolean accept) {
        Optional<Withdrawal> withdrawal = withdrawalRepository.findById(withdrawalId);
        if (withdrawal.isEmpty()) {
            throw new RuntimeException("withdrawal with id " + withdrawalId + " not found");
        }
        Withdrawal withdrawal1 = withdrawal.get();
        withdrawal1.setDate(LocalDateTime.now());
        if(accept) withdrawal1.setStatus(WithdrawalStatus.SUCCESS);
        else withdrawal1.setStatus(WithdrawalStatus.DECLINED);

        return withdrawalRepository.save(withdrawal1);
    }

    @Override
    public List<Withdrawal> getUserWithdrawalsHistory(User user) {
        return withdrawalRepository.findByUserId(user.getId());
    }

    @Override
    public List<Withdrawal> getAllWithdrawalsRequest() {
        return withdrawalRepository.findAll();
    }
}
