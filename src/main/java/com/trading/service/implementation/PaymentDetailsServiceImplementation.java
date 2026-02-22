package com.trading.service.implementation;

import com.trading.model.PaymentDetails;
import com.trading.model.User;
import com.trading.repository.PaymentDetailsRepository;
import com.trading.service.PaymentDetailsService;
import org.springframework.stereotype.Service;

@Service
public class PaymentDetailsServiceImplementation implements PaymentDetailsService {
    private final PaymentDetailsRepository paymentDetailsRepository;

    public PaymentDetailsServiceImplementation(PaymentDetailsRepository paymentDetailsRepository) {
        this.paymentDetailsRepository = paymentDetailsRepository;
    }

    @Override
    public PaymentDetails addPaymentDetails(User user, String accountNumber, String accountHolderName, String ifsc, String bankName) {
        PaymentDetails paymentDetails = new PaymentDetails();
        paymentDetails.setUser(user);
        paymentDetails.setAccountNumber(accountNumber);
        paymentDetails.setAccountHolderName(accountHolderName);
        paymentDetails.setIfsc(ifsc);
        paymentDetails.setBankName(bankName);
        return paymentDetailsRepository.save(paymentDetails);
    }

    @Override
    public PaymentDetails getUserPaymentDetails(User user) {
        return paymentDetailsRepository.findByUserId(user.getId());
    }
}
