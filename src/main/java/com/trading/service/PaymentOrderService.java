package com.trading.service;

import com.razorpay.RazorpayException;
import com.stripe.exception.StripeException;
import com.trading.dto.response.PaymentResponse;
import com.trading.model.PaymentOrder;
import com.trading.model.User;
import com.trading.utils.PaymentMethod;

public interface PaymentOrderService {

    PaymentOrder createOrder(User user, Long amount, PaymentMethod paymentMethod);

    PaymentOrder getPaymentOrderById(Long id);

    Boolean proceedPaymentOrder(PaymentOrder paymentOrder, String paymentId) throws RazorpayException;

    PaymentResponse createRazorpayPaymentLink(User user, Long amount, Long orderId);

    PaymentResponse createStripePaymentLink(User user, Long amount, Long orderId) throws StripeException;


}
