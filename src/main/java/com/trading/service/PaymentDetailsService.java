package com.trading.service;

import com.trading.model.PaymentDetails;
import com.trading.model.User;

public interface PaymentDetailsService {
    PaymentDetails addPaymentDetails(User user, String accountNumber, String accountHolderName, String ifsc, String bankName);

    PaymentDetails getUserPaymentDetails(User user);

}
