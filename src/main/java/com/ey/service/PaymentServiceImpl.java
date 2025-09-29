package com.ey.service;

import java.util.List;
import java.util.stream.Collectors;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.ey.dto.PaymentRequest;
import com.ey.dto.PaymentResponse;
import com.ey.entity.Order;
import com.ey.entity.Payment;
import com.ey.repository.OrderRepository;
import com.ey.repository.PaymentRepository;
import com.ey.security.AuthUtil;

@Service
public class PaymentServiceImpl implements PaymentService {

    @Autowired
    private PaymentRepository paymentRepository;

    @Autowired
    private OrderRepository orderRepository;

    @Override
    public PaymentResponse makePayment(PaymentRequest request) {
    	Long userId = AuthUtil.getCurrentUserId();
        Order order = orderRepository.findById(request.getOrderId())
                .orElseThrow(() -> new RuntimeException("Order not found"));

        if (!order.getUser().getId().equals(userId)) {
            throw new RuntimeException("User is not authorized to pay for this order");
        }

        if (!order.getStatus().equals("PENDING")) {
            throw new RuntimeException("Order is not in a payable state");
        }

        if (!request.getAmount().equals(order.getTotal())) {
            throw new RuntimeException("Payment amount must match order total");
        }

        // Create payment
        Payment payment = new Payment();
        payment.setOrder(order);
        payment.setAmount(request.getAmount());
        payment.setPaymentMethod(request.getPaymentMethod());
        payment.setStatus("SUCCESS");
        
        Payment saved = paymentRepository.save(payment);

        // Update order status
        order.setStatus("CONFIRMED");
        orderRepository.save(order);

        return toResponse(saved);
    }

    @Override
    public PaymentResponse getPaymentById(Long paymentId) {
        Payment payment = paymentRepository.findById(paymentId)
                .orElseThrow(() -> new RuntimeException("Payment not found"));
        return toResponse(payment);
    }

    @Override
    public List<PaymentResponse> getPaymentsByUser() {
    	Long userId = AuthUtil.getCurrentUserId();
        List<Payment> payments = paymentRepository.findByOrderUserId(userId);
        return payments.stream()
                .map(this::toResponse)
                .collect(Collectors.toList());
    }

    @Override
    public List<PaymentResponse> getAllPayments() {
        List<Payment> payments = paymentRepository.findAll();
        return payments.stream().map(this::toResponse).collect(Collectors.toList());
    }
    
    private PaymentResponse toResponse(Payment payment) {
        PaymentResponse response = new PaymentResponse();
        response.setId(payment.getId());
        response.setOrderId(payment.getOrder().getId());
        response.setAmount(payment.getAmount());
        response.setPaymentMethod(payment.getPaymentMethod());
        response.setStatus(payment.getStatus());
        return response;
    }
}
