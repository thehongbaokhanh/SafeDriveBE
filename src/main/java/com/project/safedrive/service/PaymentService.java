package com.project.safedrive.service;

import com.project.safedrive.model.Payment;

public interface PaymentService {

    Payment processPayment(Long bookingId, Payment.PaymentMethod method);

    Payment confirmPayment(Long paymentId, String transactionId);

    Payment getPaymentByBookingId(Long bookingId);

    Payment refundPayment(Long paymentId);

    Payment failPayment(Long paymentId, String reason);
}