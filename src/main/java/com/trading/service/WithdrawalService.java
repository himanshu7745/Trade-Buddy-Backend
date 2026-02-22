package com.trading.service;

import com.trading.model.User;
import com.trading.model.Withdrawal;

import java.time.LocalDateTime;
import java.util.List;

public interface WithdrawalService {

    Withdrawal requsetWithdrawal(User user, Long amount);

    Withdrawal processWithdrawal(Long withdrawalId, boolean accept);

    List<Withdrawal> getUserWithdrawalsHistory(User user);

    List<Withdrawal> getAllWithdrawalsRequest();

}
