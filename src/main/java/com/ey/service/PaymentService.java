package com.ey.service;

import java.util.List;

import com.ey.dto.PaymentRequest;
import com.ey.dto.PaymentResponse;

public interface PaymentService {
    PaymentResponse makePayment(PaymentRequest request);
    List<PaymentResponse> getAllPayments();
    PaymentResponse getPaymentById(Long paymentId);
    List<PaymentResponse> getPaymentsByUser();
}
