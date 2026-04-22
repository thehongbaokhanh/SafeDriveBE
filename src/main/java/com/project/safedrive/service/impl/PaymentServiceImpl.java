package com.project.safedrive.service.impl;

import com.project.safedrive.model.Booking;
import com.project.safedrive.model.Payment;
import com.project.safedrive.repository.user.BookingRepository;
import com.project.safedrive.repository.user.PaymentRepository;
import com.project.safedrive.service.PaymentService;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.UUID;

@Slf4j
@Service
@RequiredArgsConstructor
@Transactional
public class PaymentServiceImpl implements PaymentService {

    private final PaymentRepository paymentRepository;
    private final BookingRepository bookingRepository;

    @Override
    public Payment processPayment(Long bookingId, Payment.PaymentMethod method) {
        log.info("💳 Processing payment for booking ID: {} with method: {}", bookingId, method);

        Booking booking = bookingRepository.findById(bookingId)
                .orElseThrow(() -> new RuntimeException("Booking not found with ID: " + bookingId));

        // Check if payment already exists
        if (booking.getPayment() != null) {
            throw new RuntimeException("Payment already exists for this booking");
        }

        // Calculate final amount
        Double amount = booking.getFinalPrice() != null ?
                booking.getFinalPrice() :
                booking.getEstimatedPrice();

        if (amount == null || amount <= 0) {
            throw new RuntimeException("Invalid payment amount");
        }

        // Create payment
        Payment payment = new Payment();
        payment.setBooking(booking);
        payment.setAmount(amount);
        payment.setMethod(method);
        payment.setStatus(Payment.PaymentStatus.PENDING);

        // Handle different payment methods
        switch (method) {
            case CASH:
                payment.setStatus(Payment.PaymentStatus.PENDING);
                payment.setTransactionId("CASH-" + UUID.randomUUID().toString());
                break;

            case MOMO:
            case VNPAY:
            case ZALOPAY:
                payment.setStatus(Payment.PaymentStatus.PROCESSING);
                payment.setTransactionId(generateTransactionId(method));
                payment.setPaymentUrl(generatePaymentUrl(booking, amount, method));
                break;
        }

        Payment savedPayment = paymentRepository.save(payment);
        log.info("✅ Payment created successfully with ID: {}", savedPayment.getId());

        return savedPayment;
    }

    @Override
    public Payment confirmPayment(Long paymentId, String transactionId) {
        log.info("✅ Confirming payment ID: {} with transaction: {}", paymentId, transactionId);

        Payment payment = paymentRepository.findById(paymentId)
                .orElseThrow(() -> new RuntimeException("Payment not found with ID: " + paymentId));

        // Validate payment can be completed
        if (payment.getStatus() == Payment.PaymentStatus.COMPLETED) {
            throw new RuntimeException("Payment is already completed");
        }

        if (payment.getStatus() == Payment.PaymentStatus.FAILED) {
            throw new RuntimeException("Payment has failed");
        }

        // Update payment status
        payment.setStatus(Payment.PaymentStatus.COMPLETED);
        payment.setTransactionId(transactionId);
        payment.setPaidAt(LocalDateTime.now());

        // Update booking if needed
        Booking booking = payment.getBooking();
        if (booking.getStatus() == Booking.BookingStatus.PENDING) {
            booking.setStatus(Booking.BookingStatus.ACCEPTED);
            bookingRepository.save(booking);
        }

        Payment confirmedPayment = paymentRepository.save(payment);
        log.info("✅ Payment confirmed successfully");

        return confirmedPayment;
    }

    @Override
    public Payment getPaymentByBookingId(Long bookingId) {
        log.info("🔍 Fetching payment for booking ID: {}", bookingId);
        return paymentRepository.findByBookingId(bookingId)
                .orElseThrow(() -> new RuntimeException("Payment not found for booking ID: " + bookingId));
    }

    @Override
    public Payment refundPayment(Long paymentId) {
        log.info("💰 Processing refund for payment ID: {}", paymentId);

        Payment payment = paymentRepository.findById(paymentId)
                .orElseThrow(() -> new RuntimeException("Payment not found with ID: " + paymentId));

        // Validate payment can be refunded
        if (payment.getStatus() != Payment.PaymentStatus.COMPLETED) {
            throw new RuntimeException("Only completed payments can be refunded");
        }

        if (payment.getMethod() == Payment.PaymentMethod.CASH) {
            throw new RuntimeException("Cash payments cannot be refunded automatically");
        }

        // Process refund (integrate with payment gateway)
        // This is a simplified version
        payment.setStatus(Payment.PaymentStatus.REFUNDED);

        Payment refundedPayment = paymentRepository.save(payment);
        log.info("✅ Payment refunded successfully");

        return refundedPayment;
    }

    @Override
    public Payment failPayment(Long paymentId, String reason) {
        log.info("❌ Marking payment ID: {} as failed. Reason: {}", paymentId, reason);

        Payment payment = paymentRepository.findById(paymentId)
                .orElseThrow(() -> new RuntimeException("Payment not found with ID: " + paymentId));

        payment.setStatus(Payment.PaymentStatus.FAILED);

        Payment failedPayment = paymentRepository.save(payment);
        log.info("✅ Payment marked as failed");

        return failedPayment;
    }

    // Helper methods
    private String generateTransactionId(Payment.PaymentMethod method) {
        String prefix = method.name().substring(0, 2);
        return prefix + "-" + UUID.randomUUID().toString().substring(0, 8).toUpperCase();
    }

    private String generatePaymentUrl(Booking booking, Double amount, Payment.PaymentMethod method) {
        // This should integrate with actual payment gateways (MOMO, VNPAY, etc.)
        return "https://payment-gateway.com/pay?amount=" + amount +
                "&bookingId=" + booking.getId() +
                "&method=" + method;
    }
}